package cse.sust.kidslearning.ui;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import cse.sust.kidslearning.R;
import cse.sust.kidslearning.databinding.ItemStoryCardBinding;
import cse.sust.kidslearning.model.Story;
import cse.sust.kidslearning.util.FontHelper;
import cse.sust.kidslearning.util.Illustrations;

/**
 * RecyclerView adapter rendering illustrated gradient cards for all short stories.
 */
public class StoryListAdapter extends RecyclerView.Adapter<StoryListAdapter.StoryViewHolder> {

    public interface OnStoryClickListener {
        void onStorySelected(@NonNull Story story);
    }

    private final List<Story> stories;
    private final OnStoryClickListener listener;

    public StoryListAdapter(@NonNull List<Story> stories, @NonNull OnStoryClickListener listener) {
        this.stories = stories;
        this.listener = listener;
    }

    @NonNull
    @Override
    public StoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemStoryCardBinding binding = ItemStoryCardBinding.inflate(
                LayoutInflater.from(parent.getContext()),
                parent,
                false
        );
        return new StoryViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull StoryViewHolder holder, int position) {
        holder.bind(stories.get(position));
    }

    @Override
    public void onViewRecycled(@NonNull StoryViewHolder holder) {
        super.onViewRecycled(holder);
        Illustrations.clear(holder.binding.ivStoryCover);
    }

    @Override
    public int getItemCount() {
        return stories.size();
    }

    final class StoryViewHolder extends RecyclerView.ViewHolder {

        final ItemStoryCardBinding binding;

        StoryViewHolder(@NonNull ItemStoryCardBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(@NonNull Story story) {
            Context context = binding.getRoot().getContext();
            boolean isBanglaLocale = "bn".equals(
                    context.getResources().getConfiguration().getLocales().get(0).getLanguage());

            binding.cardGradientBg.setBackgroundResource(story.getGradientRes());
            Illustrations.show(binding.ivStoryCover, story.getCoverImageRes(), true);
            if (isBanglaLocale) {
                binding.tvStoryTitle.setText(story.getTitleBangla());
                binding.tvStoryEnglishTitle.setText(story.getTitleEnglish());
                FontHelper.applyBanglaFont(binding.tvStoryTitle);
                FontHelper.resetToDefaultFont(binding.tvStoryEnglishTitle);
            } else {
                binding.tvStoryTitle.setText(story.getTitleEnglish());
                binding.tvStoryEnglishTitle.setText(story.getTitleBangla());
                FontHelper.resetToDefaultFont(binding.tvStoryTitle);
                FontHelper.applyBanglaFont(binding.tvStoryEnglishTitle);
            }
            binding.tvStoryMeta.setText(
                    context.getString(R.string.story_pages_format, story.getPages().size())
            );
            binding.storyCard.setOnClickListener(v -> listener.onStorySelected(story));
        }
    }
}
