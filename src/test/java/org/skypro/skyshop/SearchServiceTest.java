package org.skypro.skyshop;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.skypro.skyshop.model.search.SearchResult;
import org.skypro.skyshop.model.search.Searchable;
import org.skypro.skyshop.service.SearchService;
import org.skypro.skyshop.service.StorageService;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SearchServiceTest {

    @Mock
    private StorageService storageService;

    @InjectMocks
    private SearchService searchService;

    private static class TestSearchable implements Searchable {
        private final UUID id;
        private final String name;
        private final String term;
        private final String type;

        private TestSearchable(String name, String term, String type) {
            this.id = UUID.randomUUID();
            this.name = name;
            this.term = term;
            this.type = type;
        }

        @Override
        public String getContentType() {
            return type;
        }

        @Override
        public String getSearchTern() {
            return term;
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public UUID getId() {
            return id;
        }
    }

    @Test
    void search_whenStorageIsEmptyList() {
        when(storageService.getAllSearchables()).thenReturn(List.of());

        Collection<SearchResult> results = searchService.search("Test");

        assertThat(results).isEmpty();
    }

    @Test
    void search_whenNoMatchingObjects_returnsEmptyList() {
        Searchable s1 = new TestSearchable("Product1", "Some text", "PRODUCT");
        Searchable s2 = new TestSearchable("Article1", "Another text", "ARTICLE");
        when(storageService.getAllSearchables()).thenReturn(List.of(s1, s2));

        Collection<SearchResult> results = searchService.search("NotFoundPattern");
        assertThat(results).isEmpty();
    }

    @Test
    void search_whenMatchingObjectExists_returnsOneResult() {
        Searchable s1 = new TestSearchable("TestProduct", "This is TestProduct description", "PRODUCT");
        Searchable s2 = new TestSearchable("OtherProduct", "Nothing here", "PRODUCT");
        when(storageService.getAllSearchables()).thenReturn(List.of(s1, s2));

        Collection<SearchResult> results = searchService.search("Test");

        assertThat(results).hasSize(1);
        SearchResult result = results.iterator().next();
        assertThat(result.getName()).isEqualTo("TestProduct");
        assertThat(result.getContentType()).isEqualTo("PRODUCT");
    }
}
