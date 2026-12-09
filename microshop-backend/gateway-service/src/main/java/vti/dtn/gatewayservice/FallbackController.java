package vti.dtn.gatewayservice;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

public class FallbackController {/** Circuit breaker mo / service cham -> tra loi ngay 503 thay vi de user cho. */
@RequestMapping("/fallback/{service}")
ResponseEntity<ProblemDetail> fallback(@PathVariable String service) {
    ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.SERVICE_UNAVAILABLE,
            service + " tạm thời không phản hồi, vui lòng thử lại sau.");
    problem.setTitle("Service Unavailable");
    return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(problem);
}
}
