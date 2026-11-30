package ch.bbw.payment_service;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/payments")
public class PaymentController {

    public record PaymentRequest(Long orderId, double amount) {}

    @PostMapping
    public String processPayment(@RequestBody PaymentRequest req) {
        if (req.amount() > 1000.0) {
            throw new ResponseStatusException(HttpStatus.PAYMENT_REQUIRED, "Credit limit exceeded");
        }
        return "PAYMENT_SUCCESS";
    }
}