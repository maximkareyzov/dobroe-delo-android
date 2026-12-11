package com.dobroedelo.charity.ui.favorites;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.dobroedelo.charity.R;

public class FavoritesFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_placeholder, container, false);
        ((TextView) view.findViewById(R.id.tvPlaceholderTitle)).setText(R.string.placeholder_favorites_title);
        ((TextView) view.findViewById(R.id.tvPlaceholderDesc)).setText(R.string.placeholder_favorites_desc);
        return view;
    }
}
