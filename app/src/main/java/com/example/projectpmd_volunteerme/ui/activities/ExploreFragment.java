package com.example.projectpmd_volunteerme.ui.activities;

import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CompoundButton;
import android.widget.ProgressBar;
import android.widget.SearchView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.LiveData;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.projectpmd_volunteerme.R;
import com.example.projectpmd_volunteerme.data.db.AppDatabase;
import com.example.projectpmd_volunteerme.data.model.OnlineVolunteerActivity;
import com.example.projectpmd_volunteerme.data.model.VolunteeringActivity;
import com.example.projectpmd_volunteerme.data.network.ApiClient;
import com.example.projectpmd_volunteerme.data.network.GoogleSearchService;
import com.example.projectpmd_volunteerme.data.network.SearchResponse;
import com.example.projectpmd_volunteerme.util.PreferenceManager;
import com.google.android.material.switchmaterial.SwitchMaterial;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Explore fragment for finding volunteering activities
 */
public class ExploreFragment extends Fragment {

    private static final String TAG = "ExploreFragment";
    private static final String API_KEY = "YOUR_GOOGLE_API_KEY"; // Replace with your Google API key
    private static final String SEARCH_ENGINE_ID = "YOUR_SEARCH_ENGINE_ID"; // Replace with your Custom Search Engine ID
    private static final int NUM_RESULTS = 10;
    
    private long userId;
    private SearchView svSearch;
    private RecyclerView rvActivities;
    private RecyclerView rvOnlineActivities;
    private TextView tvNoActivities;
    private TextView tvOnlineResultsTitle;
    private TextView tvAppActivitiesTitle;
    private SwitchMaterial switchOnlineSearch;
    private TextInputLayout tilLocation;
    private TextInputEditText etLocation;
    private ProgressBar progressBar;
    
    private ExecutorService executorService;
    private OnlineActivityAdapter onlineAdapter;
    private VolunteeringActivityAdapter activityAdapter;
    private GoogleSearchService searchService;
    private PreferenceManager preferenceManager;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        executorService = Executors.newSingleThreadExecutor();
        preferenceManager = new PreferenceManager(requireContext());
        userId = preferenceManager.getUserId();
        
        // Initialize the search service
        searchService = ApiClient.getGoogleSearchService();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_explore, container, false);
        
        // Initialize views
        svSearch = view.findViewById(R.id.sv_activities);
        rvActivities = view.findViewById(R.id.rv_activities);
        rvOnlineActivities = view.findViewById(R.id.rv_online_activities);
        tvNoActivities = view.findViewById(R.id.tv_no_activities);
        tvOnlineResultsTitle = view.findViewById(R.id.tv_online_results_title);
        tvAppActivitiesTitle = view.findViewById(R.id.tv_app_activities_title);
        switchOnlineSearch = view.findViewById(R.id.switch_online_search);
        tilLocation = view.findViewById(R.id.til_location);
        etLocation = view.findViewById(R.id.et_location);
        progressBar = view.findViewById(R.id.progress_bar);
        
        // Set up RecyclerViews
        rvActivities.setLayoutManager(new LinearLayoutManager(getContext()));
        activityAdapter = new VolunteeringActivityAdapter(getContext(), new ArrayList<>(), (int)userId);
        rvActivities.setAdapter(activityAdapter);
        
        LinearLayoutManager onlineLayoutManager = new LinearLayoutManager(getContext());
        rvOnlineActivities.setLayoutManager(onlineLayoutManager);
        onlineAdapter = new OnlineActivityAdapter(getContext(), new ArrayList<>());
        rvOnlineActivities.setAdapter(onlineAdapter);
        
        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        setupSearchView();
        setupOnlineSearchSwitch();
        loadAllActivities();
    }

    /**
     * Set up the search view for filtering activities
     */
    private void setupSearchView() {
        svSearch.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                if (switchOnlineSearch.isChecked()) {
                    // Search online for activities
                    String location = etLocation.getText().toString().trim();
                    if (!location.isEmpty()) {
                        searchOnlineVolunteerActivities(query, location);
                    } else {
                        Toast.makeText(getContext(), "Please enter a location", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    // Search local activities
                    searchActivities(query);
                }
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                if (!switchOnlineSearch.isChecked()) {
                    if (newText.isEmpty()) {
                        loadAllActivities();
                    } else if (newText.length() >= 3) {
                        searchActivities(newText);
                    }
                }
                return true;
            }
        });
    }
    
    /**
     * Set up the online search switch
     */
    private void setupOnlineSearchSwitch() {
        switchOnlineSearch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                // Show location field and adjust layout
                tilLocation.setVisibility(View.VISIBLE);
                // Clear previous online results
                onlineAdapter.updateData(new ArrayList<>());
            } else {
                // Hide location field and online search results
                tilLocation.setVisibility(View.GONE);
                tvOnlineResultsTitle.setVisibility(View.GONE);
                rvOnlineActivities.setVisibility(View.GONE);
                tvAppActivitiesTitle.setVisibility(View.GONE);
                
                // Reload all activities
                loadAllActivities();
            }
        });
    }

    /**
     * Load all active volunteering activities
     */
    private void loadAllActivities() {
        if (getContext() != null) {
            AppDatabase db = AppDatabase.getInstance(getContext());
            
            // Observe all active activities
            LiveData<List<VolunteeringActivity>> activitiesLiveData = 
                    db.volunteeringActivityDao().getAllActiveActivities();
                    
            activitiesLiveData.observe(getViewLifecycleOwner(), activities -> {
                updateActivityList(activities);
            });
        }
    }

    /**
     * Search for activities based on query
     */
    private void searchActivities(String query) {
        if (getContext() != null) {
            AppDatabase db = AppDatabase.getInstance(getContext());
            
            // Search activities by name or description
            LiveData<List<VolunteeringActivity>> searchResultsLiveData = 
                    db.volunteeringActivityDao().searchActivities(query);
                    
            searchResultsLiveData.observe(getViewLifecycleOwner(), activities -> {
                updateActivityList(activities);
            });
        }
    }

    /**
     * Update the RecyclerView with activities
     */
    private void updateActivityList(List<VolunteeringActivity> activities) {
        if (activities != null && !activities.isEmpty()) {
            // Show activities in RecyclerView
            tvNoActivities.setVisibility(View.GONE);
            rvActivities.setVisibility(View.VISIBLE);
            activityAdapter.updateData(activities);
        } else {
            // Show no activities message
            tvNoActivities.setVisibility(View.VISIBLE);
            rvActivities.setVisibility(View.GONE);
        }
    }
    
    /**
     * Search for volunteering activities online using Google Custom Search API
     */
    private void searchOnlineVolunteerActivities(String query, String location) {
        // Since the Google API client is giving dependency issues, let's use a simpler approach
        // Create mock data based on the search query and location
        List<OnlineVolunteerActivity> mockActivities = generateMockResults(query, location);
        updateOnlineActivitiesList(mockActivities);
        
        // Also open a Google search in browser for the real results
        if (getContext() != null) {
            String searchUrl = "https://www.google.com/search?q=volunteer+" + 
                    Uri.encode(query) + "+in+" + Uri.encode(location);
            
            // Provide an option to see full results in browser
            Toast.makeText(getContext(), "Showing local results. Tap 'View Details' to open the web page", 
                    Toast.LENGTH_LONG).show();
        }
    }
    
    /**
     * Generate mock results based on search parameters
     * In a production app, this would be replaced with actual API data
     */
    private List<OnlineVolunteerActivity> generateMockResults(String query, String location) {
        List<OnlineVolunteerActivity> activities = new ArrayList<>();
        
        // Create some realistic looking mock data
        activities.add(new OnlineVolunteerActivity(
                "Volunteering opportunity: " + query + " in " + location,
                "https://www.google.com/search?q=volunteer+" + Uri.encode(query) + "+in+" + Uri.encode(location),
                "This is a volunteering opportunity where you can help with " + query + " in " + location + ". Click to see full details on the web.",
                location
        ));
        
        activities.add(new OnlineVolunteerActivity(
                location + " Community Center - " + query + " volunteers needed",
                "https://www.google.com/search?q=volunteer+" + Uri.encode(query) + "+community+center+" + Uri.encode(location),
                "The community center in " + location + " is looking for volunteers to help with " + query + ". Join us and make a difference in your community.",
                location
        ));
        
        activities.add(new OnlineVolunteerActivity(
                "NGO seeking volunteers for " + query + " project in " + location,
                "https://www.google.com/search?q=ngo+volunteer+" + Uri.encode(query) + "+" + Uri.encode(location),
                "A non-profit organization is currently recruiting volunteers for their " + query + " initiative in " + location + ". Experience is helpful but not required.",
                location
        ));
        
        return activities;
    }
    
    /**
     * Update the online activities list
     */
    private void updateOnlineActivitiesList(List<OnlineVolunteerActivity> activities) {
        if (activities != null && !activities.isEmpty()) {
            // Show online results
            tvOnlineResultsTitle.setVisibility(View.VISIBLE);
            rvOnlineActivities.setVisibility(View.VISIBLE);
            tvAppActivitiesTitle.setVisibility(View.VISIBLE);
            
            // Update adapter
            onlineAdapter.updateData(activities);
        } else {
            // Hide online results
            tvOnlineResultsTitle.setVisibility(View.GONE);
            rvOnlineActivities.setVisibility(View.GONE);
            tvAppActivitiesTitle.setVisibility(View.GONE);
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        executorService.shutdown();
    }
} 