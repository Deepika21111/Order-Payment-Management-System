package com.opms.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.opms.dto.*;
import com.opms.entity.Inventory;
import com.opms.entity.Product;
import com.opms.exception.ResourceNotFoundException;
import com.opms.repository.InventoryRepository;
import com.opms.repository.ProductRepository;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final InventoryRepository inventoryRepository;

    public ProductService(ProductRepository productRepository,
                          InventoryRepository inventoryRepository) {
        this.productRepository = productRepository;
        this.inventoryRepository = inventoryRepository;
    }

    public ProductResponse createProduct(ProductCreateRequest req) {

        Product product = new Product();
        product.setName(req.getName());
        product.setPrice(req.getPrice());
        product.setDescription(req.getDescription());

        // Save product first to get ID
        Product savedProduct = productRepository.save(product);

        Inventory inventory = new Inventory();
        inventory.setProduct(savedProduct);
        inventory.setStock(req.getInitialStock());
        inventoryRepository.save(inventory);

        return toResponse(savedProduct, inventory.getStock());
    }

    public ProductResponse updateProduct(Long productId, ProductUpdateRequest req) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + productId));

        product.setName(req.getName());
        product.setPrice(req.getPrice());
        product.setDescription(req.getDescription());

        Product saved = productRepository.save(product);

        Integer stock = inventoryRepository.findByProductId(productId)
                .map(Inventory::getStock)
                .orElse(0);

        return toResponse(saved, stock);
    }

    public ProductResponse getProduct(Long productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + productId));

        Inventory inv = inventoryRepository.findByProductId(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Inventory not found for product: " + productId));

        return toResponse(product, inv.getStock());
    }

    public void deleteProduct(Long productId) {
        // ensure exists
        productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + productId));

        // deleting inventory first, then product
        inventoryRepository.findByProductId(productId).ifPresent(inventoryRepository::delete);
        productRepository.deleteById(productId);
    }

    public ProductResponse updateStock(Long productId, StockUpdateRequest req) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + productId));

        Inventory inv = inventoryRepository.findByProductId(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Inventory not found for product: " + productId));

        inv.setStock(req.getStock());
        Inventory savedInv = inventoryRepository.save(inv);

        return toResponse(product, savedInv.getStock());
    }

    public Page<ProductResponse> listProducts(String search, int page, int size, String sortBy, String direction) {
        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        PageRequest pageable = PageRequest.of(page, size, sort);

        Page<Product> productsPage;
        if (search != null && !search.trim().isEmpty()) {
            productsPage = productRepository.findByNameContainingIgnoreCase(search.trim(), pageable);
        } else {
            productsPage = productRepository.findAll(pageable);
        }

        return productsPage.map(p -> {
            Integer stock = inventoryRepository.findByProductId(p.getId())
                    .map(Inventory::getStock)
                    .orElse(0);
            return toResponse(p, stock);
        });
    }

    private ProductResponse toResponse(Product p, Integer stock) {
        return new ProductResponse(
                p.getId(),
                p.getName(),
                p.getPrice(),
                p.getDescription(),
                stock
        );
    }
}
