package com.example.photoalbumapp;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.android.material.snackbar.Snackbar;

/** Home screen: the photo feed with search and paging. */
public class MainActivity extends AppCompatActivity {

    private static final int FAB_SCROLL_THRESHOLD = 12;

    private PhotoListViewModel viewModel;
    private PhotoAdapter photoAdapter;
    private RecyclerView recyclerView;
    private EditText searchEditText;
    private ProgressBar progressBarMain, progressBarBottom;
    private LinearLayout errorLayout;
    private TextView errorText;
    private ImageView errorIcon;
    private LinearLayout emptySearchLayout;
    private TextView emptySearchText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        recyclerView = findViewById(R.id.recyclerView);
        searchEditText = findViewById(R.id.searchEditText);
        ExtendedFloatingActionButton fabLocalStorage = findViewById(R.id.fabLocalStorage);
        progressBarMain = findViewById(R.id.progressBarMain);
        progressBarBottom = findViewById(R.id.progressBarBottom);
        errorLayout = findViewById(R.id.errorLayout);
        errorText = findViewById(R.id.errorText);
        errorIcon = findViewById(R.id.errorIcon);
        emptySearchLayout = findViewById(R.id.emptySearchLayout);
        emptySearchText = findViewById(R.id.emptySearchText);
        Button retryButton = findViewById(R.id.retryButton);
        Button openSavedButton = findViewById(R.id.openSavedButton);

        viewModel = new ViewModelProvider(this).get(PhotoListViewModel.class);

        recyclerView.setLayoutManager(new GridLayoutManager(this, getResources().getInteger(R.integer.photo_grid_columns)));
        photoAdapter = new PhotoAdapter(
                (photo, position) -> viewModel.toggleFavorite(photo),
                photo -> startActivity(PhotoDetailActivity.intentFor(this, photo)));
        recyclerView.setAdapter(photoAdapter);

        retryButton.setOnClickListener(v -> viewModel.retry());
        // Saved photos are stored on the phone, so they still open when the feed can't load.
        openSavedButton.setOnClickListener(v -> openSavedPhotos());

        recyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);
                if (dy > 0 && !recyclerView.canScrollVertically(1)) {
                    viewModel.loadNextPage();
                }
                // Keep the button small while browsing, full size when scrolling back up.
                if (dy > FAB_SCROLL_THRESHOLD && fabLocalStorage.isExtended()) {
                    fabLocalStorage.shrink();
                } else if (dy < -FAB_SCROLL_THRESHOLD && !fabLocalStorage.isExtended()) {
                    fabLocalStorage.extend();
                }
            }
        });

        searchEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                viewModel.setQuery(s.toString());
            }
        });

        searchEditText.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                hideKeyboard();
                return true;
            }
            return false;
        });

        fabLocalStorage.setOnClickListener(v -> openSavedPhotos());

        viewModel.getState().observe(this, this::render);
        viewModel.getPageErrors().observe(this, event -> {
            LoadError error = event.getContentIfNotHandled();
            if (error != null) {
                Snackbar.make(recyclerView, error.getMessageRes(), Snackbar.LENGTH_LONG)
                        .setAction(R.string.action_retry, v -> viewModel.retry())
                        .show();
            }
        });
        viewModel.getMessages().observe(this, event -> {
            Integer message = event.getContentIfNotHandled();
            if (message != null) {
                Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
            }
        });

        // Keeps the feed already loaded when the screen rotates.
        viewModel.start();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Favorites may have changed on the saved photos screen.
        viewModel.refreshFavorites();
    }

    private void render(FeedState state) {
        photoAdapter.submitList(state.photos);

        progressBarMain.setVisibility(state.loadingFirstPage ? View.VISIBLE : View.GONE);
        progressBarBottom.setVisibility(state.loadingMore ? View.VISIBLE : View.GONE);

        boolean showError = state.fullScreenError != null;
        errorLayout.setVisibility(showError ? View.VISIBLE : View.GONE);
        if (showError) {
            errorText.setText(state.fullScreenError.getMessageRes());
            errorIcon.setImageResource(state.fullScreenError.isConnectionProblem()
                    ? R.drawable.ic_cloud_off
                    : R.drawable.ic_photo_library);
        }

        if (state.noSearchResults) {
            emptySearchText.setText(getString(R.string.search_no_results, state.query));
        }
        emptySearchLayout.setVisibility(state.noSearchResults ? View.VISIBLE : View.GONE);
    }

    private void openSavedPhotos() {
        startActivity(new Intent(this, LikedPhotosActivity.class));
    }

    private void hideKeyboard() {
        InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
        if (imm != null) {
            imm.hideSoftInputFromWindow(searchEditText.getWindowToken(), 0);
        }
        searchEditText.clearFocus();
    }
}
