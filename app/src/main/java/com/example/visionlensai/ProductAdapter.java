package com.example.visionlensai;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.FragmentActivity;
import androidx.recyclerview.widget.RecyclerView;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ProductViewHolder> {

    private final List<Product> productList;
    private final String userEmail;
    private Map<Integer, Integer> reservedSeatsMap = new HashMap<>();
    private boolean isGrid;
    private int lastAnimatedPosition = -1;

    public ProductAdapter(List<Product> productList, String userEmail, boolean isGrid) {
        this.productList = productList;
        this.userEmail = userEmail;
        this.isGrid = isGrid;
    }

    public void setReservedSeatsMap(Map<Integer, Integer> map) {
        this.reservedSeatsMap = map != null ? map : new HashMap<>();
    }

    public void setGrid(boolean grid) {
        isGrid = grid;
        lastAnimatedPosition = -1;
        notifyDataSetChanged();
    }

    public void resetAnimations() {
        lastAnimatedPosition = -1;
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        int layoutId = isGrid ? R.layout.item_product_grid : R.layout.item_product;
        View view = LayoutInflater.from(parent.getContext()).inflate(layoutId, parent, false);
        return new ProductViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        Product product = productList.get(position);
        Context context = holder.itemView.getContext();

        holder.tvTitle.setText(product.getTitle());

        if (holder.tvDescription != null) {
            holder.tvDescription.setText(product.getDescription());
        }

        ImageUtils.loadTourImage(
                context,
                holder.ivImage,
                product.getImageUri(),
                product.getImageResId(),
                product.getImageResName()
        );

        Integer reservedObj = reservedSeatsMap.get(product.getId());
        int reserved = reservedObj != null ? reservedObj : 0;
        int availableSeats = Math.max(0, product.getTotalSeats() - reserved);

        if (holder.tvSeatBadge != null) {
            if (availableSeats > 0) {
                holder.tvSeatBadge.setText(availableSeats + " Seats Left");
                if (!isGrid) {
                    holder.tvSeatBadge.setBackgroundResource(R.drawable.bg_badge_confirmed);
                }
            } else {
                holder.tvSeatBadge.setText("Full");
                if (!isGrid) {
                    holder.tvSeatBadge.setBackgroundResource(R.drawable.bg_badge_danger);
                }
            }
        }

        if (isGrid) {
            holder.tvPriceRating.setText(product.getPrice() + " • " + product.getCountry());
        } else {
            holder.tvPriceRating.setText(product.getPrice() + "  •  " + product.getDuration() + "  •  " + product.getCountry());
        }

        holder.btnPrimary.setOnClickListener(v -> {
            if (v.getContext() instanceof FragmentActivity) {
                FragmentActivity activity = (FragmentActivity) v.getContext();
                TourDetailsDialogFragment dialog = TourDetailsDialogFragment.newInstance(
                        userEmail,
                        product.getId(),
                        product.getTitle(),
                        product.getCountry(),
                        product.getContinent(),
                        product.getDuration(),
                        product.getPrice(),
                        product.getDescription(),
                        product.getImageResId(),
                        product.getImageResName(),
                        product.getImageUri(),
                        product.getMapUrl(),
                        product.getTotalSeats()
                );
                dialog.show(activity.getSupportFragmentManager(), "TourDetailsDialog");
            }
        });

        if (holder.btnSecondary != null && holder.btnSecondary.getVisibility() == View.VISIBLE) {
            holder.btnSecondary.setOnClickListener(v -> {
                try {
                    Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(product.getMapUrl()));
                    v.getContext().startActivity(intent);
                } catch (Exception e) {
                    Toast.makeText(v.getContext(), "Opening Map for " + product.getTitle() + "...", Toast.LENGTH_SHORT).show();
                }
            });
        }

        int adapterPos = holder.getAdapterPosition();
        if (adapterPos > lastAnimatedPosition) {
            holder.itemView.setAlpha(0f);
            holder.itemView.setTranslationY(28f);
            holder.itemView.animate()
                    .alpha(1f)
                    .translationY(0f)
                    .setDuration(300)
                    .setStartDelay(Math.min(adapterPos, 6) * 35L)
                    .setInterpolator(new DecelerateInterpolator())
                    .start();
            lastAnimatedPosition = adapterPos;
        }
    }

    @Override
    public int getItemCount() {
        return productList != null ? productList.size() : 0;
    }

    public static class ProductViewHolder extends RecyclerView.ViewHolder {
        ImageView ivImage;
        TextView tvTitle;
        TextView tvPriceRating;
        TextView tvDescription;
        TextView tvSeatBadge;
        Button btnPrimary;
        Button btnSecondary;

        public ProductViewHolder(@NonNull View itemView) {
            super(itemView);
            ivImage = itemView.findViewById(R.id.ivProductImage);
            tvTitle = itemView.findViewById(R.id.tvProductTitle);
            tvPriceRating = itemView.findViewById(R.id.tvProductPriceRating);
            tvDescription = itemView.findViewById(R.id.tvProductDescription);
            tvSeatBadge = itemView.findViewById(R.id.tvCardSeatBadge);
            btnPrimary = itemView.findViewById(R.id.btnPrimaryAction);
            btnSecondary = itemView.findViewById(R.id.btnSecondaryInfo);
        }
    }
}
