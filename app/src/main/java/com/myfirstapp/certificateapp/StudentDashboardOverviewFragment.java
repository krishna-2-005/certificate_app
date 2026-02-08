package com.myfirstapp.certificateapp;

import android.database.Cursor;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.myfirstapp.certificateapp.databinding.FragmentStudentDashboardOverviewBinding;

public class StudentDashboardOverviewFragment extends Fragment {

    private FragmentStudentDashboardOverviewBinding binding;
    private DatabaseHelper dbHelper;
    private UserSessionManager sessionManager;

    public static StudentDashboardOverviewFragment newInstance() {
        return new StudentDashboardOverviewFragment();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentStudentDashboardOverviewBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        dbHelper = DatabaseHelper.getInstance(requireContext());
        sessionManager = new UserSessionManager(requireContext());
        populateMetrics();

        binding.btnExploreInternships.setOnClickListener(v -> {
            if (getActivity() instanceof StudentDashboardActivity) {
                ((StudentDashboardActivity) getActivity()).openInternshipsSection();
            }
        });
    }

    private void populateMetrics() {
        long accountId = sessionManager.getAccountId();
        if (accountId == -1) {
            accountId = dbHelper.getDefaultAccountIdForRole("STUDENT");
        }

        int total = dbHelper.getCertificateCount(accountId);
        int pending = dbHelper.getCertificateCountByStatus(accountId, "Pending");
        int verified = dbHelper.getCertificateCountByStatus(accountId, "Verified");
        int rejected = dbHelper.getCertificateCountByStatus(accountId, "Rejected");

        binding.tvTotalCertificates.setText(String.valueOf(total));
        binding.tvPendingReviews.setText(String.valueOf(pending));
        binding.tvVerifiedCertificates.setText(String.valueOf(verified));
        binding.tvRejectedCertificates.setText(String.valueOf(rejected));
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
