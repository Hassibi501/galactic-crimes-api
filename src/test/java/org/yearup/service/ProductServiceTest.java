package org.yearup.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.yearup.models.Product;
import org.yearup.repository.ProductRepository;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository mockProductRepository;

    @InjectMocks
    private ProductService productService;

    private Product createTestProduct(int id, BigDecimal price, int categoryId, String subCategory, boolean isFeatured) {
        return new Product(id, "Test Product " + id, price, categoryId, "Test description", subCategory, 10, isFeatured, "test.jpg");
    }

    @Test
    void search_allFiltersNull_returnsAllProductsIncludingFeaturedAndNonFeatured() {
        // Arrange
        Product testFeaturedProduct = createTestProduct(1, new BigDecimal("29.99"), 1, "Black", true);
        Product testRegularProduct = createTestProduct(2, new BigDecimal("49.99"), 2, "Blue", false);

        when(mockProductRepository.findAll()).thenReturn(List.of(testFeaturedProduct, testRegularProduct));

        // Act
        List<Product> result = productService.search(null, null, null, null);

        // Assert
        assertEquals(2, result.size());
        assertTrue(result.containsAll(List.of(testFeaturedProduct, testRegularProduct)));

        verify(mockProductRepository).findAll();
        verify(mockProductRepository, never()).findByCategoryId(anyInt());
    }

    @Test
    void search_categoryIdOnly_callsFindByCategoryIdAndReturnsMatchingProducts() {
        // Arrange
        Product testProduct1 = createTestProduct(1, new BigDecimal("29.99"), 1, "Black", false);
        Product testProduct2 = createTestProduct(2, new BigDecimal("29.99"), 2, "Black", true);

        when(mockProductRepository.findByCategoryId(1)).thenReturn(List.of(testProduct1));
        when(mockProductRepository.findByCategoryId(2)).thenReturn(List.of(testProduct2));

        // Act
        List<Product> result1 = productService.search(1, null, null, null);
        List<Product> result2 = productService.search(2, null, null, null);


        // Assert
        assertEquals(1, result1.size());
        assertEquals(1, result2.size());

        assertEquals(testProduct1, result1.get(0));
        assertEquals(testProduct2, result2.get(0));


        verify(mockProductRepository).findByCategoryId(1);
        verify(mockProductRepository).findByCategoryId(2);
        verify(mockProductRepository, never()).findAll();
    }

    @Test
    void search_minPriceOnly_includesEqualAndHigherPricesAcrossScalesAndExcludesLower() {
        // Arrange
        Product testProductBelow25 = createTestProduct(1, new BigDecimal("24.99"), 1, "Black", false);
        Product testProductEqual25 = createTestProduct(2, new BigDecimal("25.00"), 1, "Black", false);
        Product testProductAbove25 = createTestProduct(3, new BigDecimal("50.00"), 1, "Black", false);

        when(mockProductRepository.findAll()).thenReturn(List.of(testProductBelow25, testProductEqual25, testProductAbove25));

        // Act
        List<Product> result = productService.search(null, new BigDecimal("25"), null, null);

        // Assert
        assertEquals(2, result.size());
        assertTrue(result.containsAll(List.of(testProductEqual25, testProductAbove25)));
        assertFalse(result.contains(testProductBelow25));
    }

    @Test
    void search_maxPriceOnly_keepsLowerAndEqualPricesAndDropsHigher() {
        // Arrange
        Product testProductBelow50 = createTestProduct(1, new BigDecimal("20.00"), 1, "Black", false);
        Product testProductEqual50 = createTestProduct(2, new BigDecimal("50.00"), 1, "Black", false);
        Product testProductAbove50 = createTestProduct(3, new BigDecimal("50.01"), 1, "Black", false);

        when(mockProductRepository.findAll()).thenReturn(List.of(testProductBelow50, testProductEqual50, testProductAbove50));

        // Act
        List<Product> result = productService.search(null, null, new BigDecimal("50"), null);

        // Assert
        assertEquals(2, result.size());
        assertTrue(result.containsAll(List.of(testProductBelow50, testProductEqual50)));
        assertFalse(result.contains(testProductAbove50));
    }

    @Test
    void search_subCategoryOnly_ignoresCaseAndSkipsNullSubCategories() {
        // Arrange
        Product testProductTitleCase = createTestProduct(1, new BigDecimal("29.99"), 1, "Black", false);
        Product testProductUpperCase = createTestProduct(2, new BigDecimal("39.99"), 1, "BLACK", false);
        Product testProductOtherColor = createTestProduct(3, new BigDecimal("49.99"), 1, "Blue", false);
        Product testProductNullSub = createTestProduct(4, new BigDecimal("59.99"), 1, null, false);

        when(mockProductRepository.findAll()).thenReturn(List.of(
                testProductTitleCase, testProductUpperCase, testProductOtherColor, testProductNullSub
        ));

        // Act
        List<Product> result = productService.search(null, null, null, "black");

        // Assert
        assertEquals(2, result.size());
        assertTrue(result.containsAll(List.of(testProductTitleCase, testProductUpperCase)));
        assertFalse(result.contains(testProductOtherColor));
        assertFalse(result.contains(testProductNullSub));
    }

    @Test
    void search_blankOrWhitespaceSubCategory_returnsAllProducts() {
        // Arrange
        Product testProduct1 = createTestProduct(1, new BigDecimal("29.99"), 1, "Black", false);
        Product testProduct2 = createTestProduct(2, new BigDecimal("49.99"), 2, "Blue", true);

        when(mockProductRepository.findAll()).thenReturn(List.of(testProduct1, testProduct2));

        // Act
        List<Product> resultEmpty = productService.search(null, null, null, "");
        List<Product> resultSpaces = productService.search(null, null, null, "   ");

        // Assert
        assertEquals(2, resultEmpty.size());
        assertTrue(resultEmpty.containsAll(List.of(testProduct1, testProduct2)));
        assertEquals(2, resultSpaces.size());
        assertTrue(resultSpaces.containsAll(List.of(testProduct1, testProduct2)));
    }

    @Test
    void search_allFiltersCombined_returnsOnlyExactMatch() {
        // Arrange
        Product testProductTooCheap = createTestProduct(1, new BigDecimal("10.00"), 1, "Black", false);
        Product testProductTooExpensive = createTestProduct(2, new BigDecimal("60.00"), 1, "Black", false);
        Product testProductWrongSub = createTestProduct(3, new BigDecimal("30.00"), 1, "Blue", false);
        Product testProductExactMatch = createTestProduct(4, new BigDecimal("30.00"), 1, "Black", true);

        when(mockProductRepository.findByCategoryId(1)).thenReturn(List.of(
                testProductTooCheap, testProductTooExpensive, testProductWrongSub, testProductExactMatch
        ));

        // Act
        List<Product> result = productService.search(1, new BigDecimal("20"), new BigDecimal("50"), "black");

        // Assert
        assertEquals(1, result.size());
        assertEquals(testProductExactMatch, result.get(0));
        verify(mockProductRepository).findByCategoryId(1);
        verify(mockProductRepository, never()).findAll();
    }

    @Test
    void search_impossiblePriceRangeOrNoMatch_returnsEmptyList() {
        // Arrange
        Product testProduct1 = createTestProduct(1, new BigDecimal("25.00"), 1, "Black", false);
        Product testProduct2 = createTestProduct(2, new BigDecimal("75.00"), 1, "Blue", false);

        when(mockProductRepository.findAll()).thenReturn(List.of(testProduct1, testProduct2));

        // Act
        List<Product> resultImpossibleRange = productService.search(null, new BigDecimal("100"), new BigDecimal("50"), null);
        List<Product> resultNoMatch = productService.search(null, null, null, "Green");

        // Assert
        assertTrue(resultImpossibleRange.isEmpty());
        assertTrue(resultNoMatch.isEmpty());
    }

    // TEST #9: Repository returns an empty catalog
    @Test
    void search_emptyCatalog_returnsEmptyList() {
        // Arrange
        when(mockProductRepository.findAll()).thenReturn(List.of());

        // Act
        List<Product> result = productService.search(null, new BigDecimal("10"), new BigDecimal("100"), "Black");

        // Assert
        assertTrue(result.isEmpty());
    }
}
