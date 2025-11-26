package com.is1102.solidarityhub.layerbackend.backend;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Pagina<T> {
    private List<T> content;
    private PageableInfo pageable;
    private boolean last;
    private long totalElements;
    private int totalPages;
    private int size;
    private int number;
    private SortInfo sort;
    private int numberOfElements;
    private boolean first;
    private boolean empty;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class PageableInfo {
        private int pageNumber;
        private int pageSize;
        private SortInfo sort;
        private long offset;
        private boolean paged;
        private boolean unpaged;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class SortInfo {
        private boolean empty;
        private boolean sorted;
        private boolean unsorted;
    }
}
