package com.example.projectpmd_volunteerme.ui.certificates;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.projectpmd_volunteerme.R;
import com.example.projectpmd_volunteerme.data.db.AppDatabase;
import com.example.projectpmd_volunteerme.data.model.Certificate;
import com.example.projectpmd_volunteerme.data.model.Volunteer;
import com.example.projectpmd_volunteerme.util.PreferenceManager;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Fragment to display and manage user's certificates
 */
public class CertificatesFragment extends Fragment {
    private static final String TAG = "CertificatesFragment";

    private RecyclerView rvCertificates;
    private CertificateAdapter adapter;
    private FloatingActionButton fabAddCertificate;
    private ExecutorService executorService;
    private PreferenceManager preferenceManager;
    private long currentUserId;
    private View emptyView;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_certificates, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        executorService = Executors.newSingleThreadExecutor();
        preferenceManager = new PreferenceManager(requireContext());
        currentUserId = preferenceManager.getUserId();
        
        initViews(view);
        setupRecyclerView();
        setupClickListeners();
        
        // Load certificates
        loadCertificates();
    }
    
    private void initViews(View view) {
        rvCertificates = view.findViewById(R.id.rv_certificates);
        fabAddCertificate = view.findViewById(R.id.fab_add_certificate);
        emptyView = view.findViewById(R.id.layout_empty_state);
    }
    
    private void setupRecyclerView() {
        adapter = new CertificateAdapter(requireContext(), new ArrayList<>());
        rvCertificates.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvCertificates.setAdapter(adapter);
    }
    
    private void setupClickListeners() {
        fabAddCertificate.setOnClickListener(v -> {
            try {
                // Navigate to add certificate activity
                Intent intent = new Intent(requireContext(), AddManualCertificateActivity.class);
                intent.putExtra("USER_ID", currentUserId);
                startActivity(intent);
            } catch (Exception e) {
                Log.e(TAG, "Error launching AddManualCertificateActivity", e);
                Toast.makeText(requireContext(), "Error launching activity", Toast.LENGTH_SHORT).show();
            }
        });
    }
    
    private void loadCertificates() {
        try {
            executorService.execute(() -> {
                try {
                    AppDatabase db = AppDatabase.getInstance(requireContext());
                    
                    // First get the volunteer record for the current user
                    Volunteer volunteer = db.volunteerDao().getVolunteerByUserIdSync(currentUserId);
                    
                    if (volunteer != null) {
                        // Now get certificates using the volunteer ID
                        List<Certificate> certificates = db.certificateDao().getCertificatesForUserSync(volunteer.getId());
                        
                        if (isAdded() && getActivity() != null) {
                            getActivity().runOnUiThread(() -> {
                                try {
                                    updateUI(certificates);
                                } catch (Exception e) {
                                    Log.e(TAG, "Error updating UI with certificates", e);
                                }
                            });
                        }
                    } else {
                        // No volunteer profile found
                        if (isAdded() && getActivity() != null) {
                            getActivity().runOnUiThread(() -> {
                                try {
                                    updateUI(new ArrayList<>());
                                    Toast.makeText(requireContext(), "No volunteer profile found", Toast.LENGTH_SHORT).show();
                                } catch (Exception e) {
                                    Log.e(TAG, "Error updating UI for empty state", e);
                                }
                            });
                        }
                    }
                } catch (Exception e) {
                    Log.e(TAG, "Error loading certificates", e);
                    if (isAdded() && getActivity() != null) {
                        getActivity().runOnUiThread(() -> {
                            Toast.makeText(requireContext(), "Error loading certificates", Toast.LENGTH_SHORT).show();
                        });
                    }
                }
            });
        } catch (Exception e) {
            Log.e(TAG, "Error starting certificate loading", e);
        }
    }
    
    private void updateUI(List<Certificate> certificates) {
        if (!isAdded()) return;
        
        adapter.updateData(certificates);
        
        // Show empty state if no certificates
        if (certificates.isEmpty()) {
            emptyView.setVisibility(View.VISIBLE);
            rvCertificates.setVisibility(View.GONE);
        } else {
            emptyView.setVisibility(View.GONE);
            rvCertificates.setVisibility(View.VISIBLE);
        }
    }
    
    @Override
    public void onResume() {
        super.onResume();
        // Reload certificates when fragment resumes
        loadCertificates();
    }
    
    @Override
    public void onDestroy() {
        super.onDestroy();
        if (executorService != null) {
            executorService.shutdown();
        }
    }
} 