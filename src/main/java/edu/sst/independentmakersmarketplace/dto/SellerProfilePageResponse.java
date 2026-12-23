package edu.sst.independentmakersmarketplace.dto;

import java.util.ArrayList;
import java.util.List;

public class SellerProfilePageResponse {

    private List<SellerProfileResponse> content = new ArrayList<>();
    private int page;
    private int size;
    private long totalElements;
    private int totalPages;
    private boolean first = true;
    private boolean last = true;

    public SellerProfilePageResponse() {
    }

    public SellerProfilePageResponse(
            List<SellerProfileResponse> content,
            int page,
            int size,
            long totalElements,
            int totalPages,
            boolean first,
            boolean last) {
        this.content = content != null ? new ArrayList<>(content) : new ArrayList<>();
        this.page = page;
        this.size = size;
        this.totalElements = totalElements;
        if (totalElements == 0) {
            this.totalPages = 0;
            this.first = true;
            this.last = true;
        } else {
            this.totalPages = totalPages;
            this.first = first;
            this.last = last;
        }
    }

    public List<SellerProfileResponse> getContent() {
        return content;
    }

    public void setContent(List<SellerProfileResponse> content) {
        this.content = content != null ? new ArrayList<>(content) : new ArrayList<>();
    }

    public int getPage() {
        return page;
    }

    public void setPage(int page) {
        this.page = page;
    }

    public int getSize() {
        return size;
    }

    public void setSize(int size) {
        this.size = size;
    }

    public long getTotalElements() {
        return totalElements;
    }

    public void setTotalElements(long totalElements) {
        this.totalElements = totalElements;
    }

    public int getTotalPages() {
        return totalPages;
    }

    public void setTotalPages(int totalPages) {
        this.totalPages = totalPages;
    }

    public boolean isFirst() {
        return first;
    }

    public void setFirst(boolean first) {
        this.first = first;
    }

    public boolean isLast() {
        return last;
    }

    public void setLast(boolean last) {
        this.last = last;
    }
}
