package cse.sust.kidslearning.ui;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import cse.sust.kidslearning.databinding.ItemStoryPageBinding;
import cse.sust.kidslearning.model.StoryPage;
import cse.sust.kidslearning.util.FontHelper;
import cse.sust.kidslearning.util.Illustrations;

/**
 * ViewPager2 adapter displaying each illustrated page of a short story.
 */
public class StoryPageAdapter extends RecyclerView.Adapter<StoryPageAdapter.PageViewHolder> {

    private final List<StoryPage> pages;

    public StoryPageAdapter(@NonNull List<StoryPage> pages) {
        this.pages = pages;
    }

    @NonNull
    @Override
    public PageViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemStoryPageBinding binding = ItemStoryPageBinding.inflate(
                LayoutInflater.from(parent.getContext()),
                parent,
                false
        );
        return new PageViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull PageViewHolder holder, int position) {
        holder.bind(pages.get(position));
    }

    @Override
    public int getItemCount() {
        return pages.size();
    }

    static final class PageViewHolder extends RecyclerView.ViewHolder {

        private final ItemStoryPageBinding binding;

        PageViewHolder(@NonNull ItemStoryPageBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(@NonNull StoryPage page) {
            binding.tvPartBadge.setText(page.getPartLabel());
            Illustrations.show(binding.ivStoryImage, page.getImageRes());
            FontHelper.applyBanglaFont(binding.tvPartBadge);
        }
    }
}
