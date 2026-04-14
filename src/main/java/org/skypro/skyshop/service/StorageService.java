package org.skypro.skyshop.service;

import org.skypro.skyshop.model.article.Article;
import org.skypro.skyshop.model.product.DiscountedProduct;
import org.skypro.skyshop.model.product.FixPriceProduct;
import org.skypro.skyshop.model.product.Product;
import org.skypro.skyshop.model.product.SimpleProduct;
import org.skypro.skyshop.model.search.Searchable;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.Optional;
import java.util.UUID;

@Service
public class StorageService {

    private final Map<UUID, Product> products = new HashMap<>();
    private final Map<UUID, Article> articles = new HashMap<>();

    public StorageService() {
        initTestData();
    }

    private void initTestData() {
        // продукты
        Product p1 = new SimpleProduct(UUID.randomUUID(), "Хлеб", 62);
        Product p2 = new SimpleProduct(UUID.randomUUID(), "Молоко", 91);
        Product p3 = new DiscountedProduct(UUID.randomUUID(), "Сыр", 255, 20);
        Product p4 = new SimpleProduct(UUID.randomUUID(), "Яблоко", 80);
        Product p5 = new SimpleProduct(UUID.randomUUID(), "Кофе", 350);
        Product p6 = new DiscountedProduct(UUID.randomUUID(), "Чай", 170, 10);
        Product p7 = new FixPriceProduct(UUID.randomUUID(), "Промо-набор");

        for (Product p : List.of(p1, p2, p3, p4, p5, p6, p7)) {
            products.put(p.getId(), p);
        }

        // статьи
        Article a1 = new Article(UUID.randomUUID(), "Яблоки - ", "Привезены прямо с Юга России");
        Article a2 = new Article(UUID.randomUUID(), "Наше молоко - ", " всегда свежее и вкусное! ");
        Article a3 = new Article(UUID.randomUUID(), "Наши Вишни - ", " Привезены прямо с Эквадора");

        for (Article a : List.of(a1, a2, a3)) {
            articles.put(a.getId(), a);
        }
    }

    public Collection<Product> getAllProducts() {
        return products.values();
    }

    public Collection<Article> getAllArticles() {
        return articles.values();
    }

    public Collection<Searchable> getAllSearchables() {
        List<Searchable> result = new ArrayList<>();
        result.addAll(products.values());
        result.addAll(articles.values());
        return result;
    }

    public Optional<Product> getProductById (UUID id) {
        return Optional.ofNullable(products.get(id));
    }
}