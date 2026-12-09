package vti.dtn.productservice.service;

import vti.dtn.productservice.common.request.ProductRequest;
import vti.dtn.productservice.common.response.PageResponse;
import vti.dtn.productservice.common.response.ProductResponse;

import java.util.List;
import java.util.UUID;

public interface ProductService {
    ProductResponse find(UUID id);
    PageResponse<ProductResponse> search(String q, int page, int size);
    ProductResponse getById(UUID id);
    ProductResponse create(ProductRequest req);
    ProductResponse update(UUID id, ProductRequest req);
    void delete(UUID id);
    List<ProductResponse> findByIds(List<UUID> ids);
}
