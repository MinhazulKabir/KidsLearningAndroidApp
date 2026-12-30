package cse.sust.kidslearning.ui;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import cse.sust.kidslearning.R;
import cse.sust.kidslearning.databinding.ItemStoryPageBinding;
import cse.sust.kidslearning.model.StoryPage;
import cse.sust.kidslearning.util.FontHelper;
import cse.sust.kidslearning.util.Illustrations;

/**
 * ViewPager2 adapter displaying each illustrated page of a short story.
 */
public class StoryPageAdapter extends RecyclerView.Adapter<StoryPageAdapter.PageViewHolder> {

    private final List<StoryPage> pages;
    private final boolean isBanglaLocale;

    public StoryPageAdapter(@NonNull List<StoryPage> pages) {
        this(pages, true);
    }

    public StoryPageAdapter(@NonNull List<StoryPage> pages, boolean isBanglaLocale) {
        this.pages = pages;
        this.isBanglaLocale = isBanglaLocale;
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
        holder.bind(pages.get(position), position, isBanglaLocale);
    }

    @Override
    public void onViewRecycled(@NonNull PageViewHolder holder) {
        super.onViewRecycled(holder);
        Illustrations.clear(holder.binding.ivStoryImage);
    }

    @Override
    public int getItemCount() {
        return pages.size();
    }

    static final class PageViewHolder extends RecyclerView.ViewHolder {

        final ItemStoryPageBinding binding;

        PageViewHolder(@NonNull ItemStoryPageBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(@NonNull StoryPage page, int position, boolean isBanglaLocale) {
            Context context = binding.getRoot().getContext();
            if (isBanglaLocale) {
                binding.tvPartBadge.setText(page.getPartLabel());
                FontHelper.applyBanglaFont(binding.tvPartBadge);
            } else {
                binding.tvPartBadge.setText(context.getString(R.string.story_part_format, position + 1));
                FontHelper.resetToDefaultFont(binding.tvPartBadge);
            }
            Illustrations.show(binding.ivStoryImage, page.getImageRes());
        }
    }
}
