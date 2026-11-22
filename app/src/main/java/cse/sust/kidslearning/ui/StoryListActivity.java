package cse.sust.kidslearning.ui;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import cse.sust.kidslearning.data.LearningRepository;
import cse.sust.kidslearning.databinding.ActivityStoryListBinding;
import cse.sust.kidslearning.util.WindowInsetsHelper;

/**
 * Displays the collection of illustrated Bangla audio stories.
 */
public class StoryListActivity extends AppCompatActivity {

    private ActivityStoryListBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityStoryListBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        WindowInsetsHelper.setupEdgeToEdge(
                this,
                binding.rootLayout,
                binding.headerContainer,
                binding.rvStories
        );

        binding.btnBack.setOnClickListener(v -> finish());

        binding.rvStories.setLayoutManager(new LinearLayoutManager(this));
        binding.rvStories.setAdapter(new StoryListAdapter(
                LearningRepository.getStories(),
                story -> startActivity(StoryReaderActivity.createIntent(this, story.getId()))
        ));
    }
}
