package com.example.a52300005_52300286.fragment.customers;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.a52300005_52300286.R;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;

public class LocationFragment extends Fragment implements OnMapReadyCallback {

    private GoogleMap googleMap;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        View view = inflater.inflate(R.layout.fragment_customer_location, container, false);

        SupportMapFragment mapFragment =
                (SupportMapFragment) getChildFragmentManager()
                        .findFragmentById(R.id.map);

        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }

        return view;
    }

    @Override
    public void onMapReady(@NonNull GoogleMap map) {
        googleMap = map;

        // Real HCMC locations but labeled Coral Bank branches
        LatLng branch1 = new LatLng(10.776889, 106.700806);
        LatLng branch2 = new LatLng(10.773615, 106.702888);
        LatLng branch3 = new LatLng(10.776120, 106.701330);
        LatLng branch4 = new LatLng(10.777560, 106.702740);
        LatLng branch5 = new LatLng(10.774210, 106.699620);
        LatLng branch6 = new LatLng(10.783450, 106.692850);
        LatLng branch7 = new LatLng(10.773120, 106.689240);
        LatLng branch8 = new LatLng(10.795020, 106.693870);
        LatLng branch9 = new LatLng(10.803600, 106.717480);
        LatLng branch10 = new LatLng(10.786210, 106.703800);
        LatLng branch11 = new LatLng(10.796820, 106.718820);
        LatLng branch12 = new LatLng(10.785820, 106.683540);
        LatLng branch13 = new LatLng(10.788920, 106.732200);
        LatLng branch14 = new LatLng(10.803290, 106.677680);
        LatLng branch15 = new LatLng(10.841350, 106.688700);

        map.addMarker(new MarkerOptions().position(branch1).title("Coral Bank – District 1 Main"));
        map.addMarker(new MarkerOptions().position(branch2).title("Coral Bank – Nguyen Hue"));
        map.addMarker(new MarkerOptions().position(branch3).title("Coral Bank – Le Loi"));
        map.addMarker(new MarkerOptions().position(branch4).title("Coral Bank – Dong Khoi"));
        map.addMarker(new MarkerOptions().position(branch5).title("Coral Bank – Ben Thanh"));
        map.addMarker(new MarkerOptions().position(branch6).title("Coral Bank – Vo Van Tan"));
        map.addMarker(new MarkerOptions().position(branch7).title("Coral Bank – Hai Ba Trung"));
        map.addMarker(new MarkerOptions().position(branch8).title("Coral Bank – Pham Viet Chanh"));
        map.addMarker(new MarkerOptions().position(branch9).title("Coral Bank – Binh Thanh"));
        map.addMarker(new MarkerOptions().position(branch10).title("Coral Bank – Tan Dinh"));
        map.addMarker(new MarkerOptions().position(branch11).title("Coral Bank – Thu Thiem"));
        map.addMarker(new MarkerOptions().position(branch12).title("Coral Bank – Nguyen Van Troi"));
        map.addMarker(new MarkerOptions().position(branch13).title("Coral Bank – Ha Huy Giap"));
        map.addMarker(new MarkerOptions().position(branch14).title("Coral Bank – Phu Nhuan"));
        map.addMarker(new MarkerOptions().position(branch15).title("Coral Bank – Go Vap"));

        // Center camera to HCMC area
        map.moveCamera(CameraUpdateFactory.newLatLngZoom(branch1, 12f));
    }


}
