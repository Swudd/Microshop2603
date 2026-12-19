package vti.dtn.productservice.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vti.dtn.productservice.common.entity.Product;
import vti.dtn.productservice.common.request.ProductRequest;
import vti.dtn.productservice.common.response.PageResponse;
import vti.dtn.productservice.common.response.ProductResponse;
import vti.dtn.productservice.repository.ProductRepository;
import vti.dtn.productservice.service.ProductService;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {
    private final ProductRepository productRepository;

    @Override
    public ProductResponse find(UUID id) {
        Optional<Product> productOpt = productRepository.findById(id);

        if (productOpt.isPresent()) {
            Product product = productOpt.get();
            return ProductResponse.from(product);
        }
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ProductResponse> search(String q, int page, int size) {
        Page<Product> result = productRepository.findByActiveTrueAndNameContainingIgnoreCase(
                q, PageRequest.of(page, size, Sort.by("name")));
        return new PageResponse<>(
                result.map(ProductResponse::from).getContent(),
                page, size, result.getTotalElements(), result.getTotalPages());
    }

    @Override
    public ProductResponse getById(UUID id) {
        return null;
    }

    @Override
    public ProductResponse create(ProductRequest req) {
        return null;
    }

    @Override
    public ProductResponse update(UUID id, ProductRequest req) {
        return null;
    }

    @Override
    public void delete(UUID id) {

    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductResponse> findByIds(List<UUID> ids) {
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }
        return productRepository.findAllById(ids).stream()
                .map(ProductResponse::from)
                .toList();
    }
}
