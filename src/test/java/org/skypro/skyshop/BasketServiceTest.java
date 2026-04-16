package org.skypro.skyshop;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.skypro.skyshop.exception.NoSuchProductException;
import org.skypro.skyshop.model.basket.ProductBasket;
import org.skypro.skyshop.model.basket.UserBasket;
import org.skypro.skyshop.model.product.Product;
import org.skypro.skyshop.service.BasketService;
import org.skypro.skyshop.service.StorageService;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BasketServiceTest {

    @Mock
    private ProductBasket productBasket;

    @Mock
    private StorageService storageService;

    @InjectMocks
    private BasketService basketService;

    // простой анонимный Product для тестов
    private Product createTestProduct(UUID id, String name, int price, boolean special) {
        return new Product(id, name) {
            @Override
            public int getPrice() {
                return price;
            }

            @Override
            public boolean isSpecial() {
                return special;
            }
        };
    }

    @Test
    void addProduct_whenProductDoesNotExist_throwsNoSuchProductException() {
        UUID invalidId = UUID.randomUUID();
        when(storageService.getProductById(invalidId)).thenReturn(Optional.empty());

        assertThrows(NoSuchProductException.class, () -> basketService.addProduct(invalidId));

        verify(productBasket, never()).addProduct(any());
    }

    @Test
    void addProduct_whenProductExists_callsBasketAddProduct() {
        UUID validId = UUID.randomUUID();
        Product product = createTestProduct(validId, "TestProduct", 100, false);
        when(storageService.getProductById(validId)).thenReturn(Optional.of(product));

        basketService.addProduct(validId);

        verify(productBasket, times(1)).addProduct(validId);
    }

    @Test
    void getUserBasket_whenBasketIsEmpty_returnsEmptyUserBasket() {
        when(productBasket.getProducts()).thenReturn(Map.of());

        UserBasket userBasket = basketService.getUserBasket();

        assertThat(userBasket.getItems()).isEmpty();
        assertThat(userBasket.getTotal()).isZero();
    }

    @Test
    void getUserBasket_whenBasketHasProducts_returnsCorrectItemsAndTotal() {
        UUID id1 = UUID.randomUUID();
        UUID id2 = UUID.randomUUID();

        Map<UUID, Integer> basketMap = new HashMap<>();
        basketMap.put(id1, 2); // 2 товара по 100
        basketMap.put(id2, 1); // 1 товар по 200

        when(productBasket.getProducts()).thenReturn(basketMap);

        Product p1 = createTestProduct(id1, "Product1", 100, false);
        Product p2 = createTestProduct(id2, "Product2", 200, true);

        when(storageService.getProductById(id1)).thenReturn(Optional.of(p1));
        when(storageService.getProductById(id2)).thenReturn(Optional.of(p2));

        UserBasket userBasket = basketService.getUserBasket();

        assertThat(userBasket.getItems()).hasSize(2);
        assertThat(userBasket.getTotal()).isEqualTo(2 * 100 + 1 * 200);
    }
}
