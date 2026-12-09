    package vti.dtn.productservice.controller;


    import lombok.RequiredArgsConstructor;
    import org.springframework.web.bind.annotation.GetMapping;
    import org.springframework.web.bind.annotation.RequestMapping;
    import org.springframework.web.bind.annotation.RequestParam;
    import org.springframework.web.bind.annotation.RestController;
    import vti.dtn.productservice.common.response.ProductResponse;
    import vti.dtn.productservice.service.ProductService;
    import org.springframework.security.access.prepost.PreAuthorize;

    import java.util.List;
    import java.util.UUID;

    /**
     * API NOI BO cho service khac (order-service) goi truc tiep, KHONG di qua gateway.
     * Chi chap nhan token client_credentials (role SERVICE).
     */
    @RestController
    @RequiredArgsConstructor
    @RequestMapping("/internal/products")
    public class InternalProductController {

        private final ProductService productService;

        /** Lay nhieu san pham trong 1 request (tranh goi N lan qua mang). */
        @PreAuthorize("hasRole('SERVICE')")
        @GetMapping
        public List<ProductResponse> findByIds(@RequestParam List<UUID> ids) {
            return productService.findByIds(ids);
        }
    }