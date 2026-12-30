package cse.sust.kidslearning.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import cse.sust.kidslearning.databinding.ItemLearningCardBinding;
import cse.sust.kidslearning.model.LearningItem;
import cse.sust.kidslearning.util.FontHelper;
import cse.sust.kidslearning.util.Illustrations;

/**
 * Reusable ViewPager2 adapter displaying alphabet and number flashcards.
 */
public class LearningCardAdapter extends RecyclerView.Adapter<LearningCardAdapter.CardViewHolder> {

    public interface OnCardClickListener {
        void onCardClick(@NonNull LearningItem item);
    }

    private final List<LearningItem> items;
    private final boolean applyBanglaFontToWord;
    private final OnCardClickListener listener;

    public LearningCardAdapter(
            @NonNull List<LearningItem> items,
            boolean applyBanglaFontToWord,
            @NonNull OnCardClickListener listener
    ) {
        this.items = items;
        this.applyBanglaFontToWord = applyBanglaFontToWord;
        this.listener = listener;
    }

    @NonNull
    @Override
    public CardViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemLearningCardBinding binding = ItemLearningCardBinding.inflate(
                LayoutInflater.from(parent.getContext()),
                parent,
                false
        );
        return new CardViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull CardViewHolder holder, int position) {
        holder.bind(items.get(position));
    }

    @Override
    public void onViewRecycled(@NonNull CardViewHolder holder) {
        super.onViewRecycled(holder);
        Illustrations.clear(holder.binding.ivIllustration);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    final class CardViewHolder extends RecyclerView.ViewHolder {

        final ItemLearningCardBinding binding;

        CardViewHolder(@NonNull ItemLearningCardBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(@NonNull LearningItem item) {
            binding.tvSymbol.setText(item.getSymbol());
            Illustrations.show(binding.ivIllustration, item.getImageRes());
            binding.tvWord.setText(item.getWord());

            if (applyBanglaFontToWord) {
                FontHelper.applyBanglaFont(binding.tvSymbol, binding.tvWord);
            }

            if (item.getSubtitle() != null && !item.getSubtitle().isEmpty()) {
                binding.tvSubtitle.setVisibility(View.VISIBLE);
                binding.tvSubtitle.setText(item.getSubtitle());
                FontHelper.applyBanglaFont(binding.tvSubtitle);
            } else {
                binding.tvSubtitle.setVisibility(View.GONE);
            }

            binding.cardContent.setOnClickListener(v -> listener.onCardClick(item));
        }
    }
}
