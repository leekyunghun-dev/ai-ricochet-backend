package com.bts.marketing.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * 결제 컨트롤러 (샘플 뼈대)
 *
 * - 토스페이먼츠 결제 연동을 위한 샘플 코드
 * - 실제 연동은 하지 않고 흐름만 주석으로 표현
 * - 향후 실제 결제 연동 시 이 뼈대를 확장하여 사용
 *
 * ========================================
 * 토스페이먼츠 결제 흐름 (참고)
 * ========================================
 *
 * 1. [클라이언트] 결제 요청
 *    → 토스페이먼츠 JavaScript SDK로 결제 위젯 호출
 *    → 사용자가 결제 수단 선택 및 결제 진행
 *
 * 2. [토스페이먼츠] 결제 승인 요청
 *    → 결제 완료 후 successUrl로 리다이렉트
 *    → paymentKey, orderId, amount 파라미터 전달
 *
 * 3. [서버] 결제 승인 처리
 *    → POST https://api.tosspayments.com/v1/payments/confirm
 *    → Header: Authorization: Basic {시크릿키:를 Base64 인코딩}
 *    → Body: { paymentKey, orderId, amount }
 *
 * 4. [서버] 결제 결과 저장
 *    → 승인 성공 시 주문 상태 업데이트
 *    → 실패 시 에러 처리 및 사용자 안내
 *
 * ========================================
 */
@Controller
@RequestMapping("/payment")
public class PaymentController {

    /**
     * 결제 샘플 페이지
     *
     * - 토스페이먼츠 결제 위젯 연동 샘플
     * - 실제 결제는 진행되지 않음
     * - 결제 흐름을 UI로 확인할 수 있는 데모 페이지
     */
    @GetMapping("/sample")
    public String paymentSample() {
        return "payment";
    }

    /*
     * ========================================
     * 향후 구현 예정 API (주석 처리)
     * ========================================
     *
     * // 결제 승인 처리
     * @PostMapping("/confirm")
     * @ResponseBody
     * public ResponseEntity<?> confirmPayment(
     *         @RequestParam String paymentKey,
     *         @RequestParam String orderId,
     *         @RequestParam Long amount) {
     *
     *     // 1. 주문 정보 검증 (orderId, amount 일치 여부)
     *     // Order order = orderService.findByOrderId(orderId);
     *     // if (order == null || !order.getAmount().equals(amount)) {
     *     //     return ResponseEntity.badRequest().body("주문 정보가 일치하지 않습니다.");
     *     // }
     *
     *     // 2. 토스페이먼츠 결제 승인 API 호출
     *     // String secretKey = "test_sk_xxxxxxxxxxxx"; // 실제 시크릿키
     *     // String credentials = Base64.getEncoder()
     *     //     .encodeToString((secretKey + ":").getBytes());
     *     //
     *     // RestTemplate restTemplate = new RestTemplate();
     *     // HttpHeaders headers = new HttpHeaders();
     *     // headers.set("Authorization", "Basic " + credentials);
     *     // headers.setContentType(MediaType.APPLICATION_JSON);
     *     //
     *     // Map<String, Object> body = new HashMap<>();
     *     // body.put("paymentKey", paymentKey);
     *     // body.put("orderId", orderId);
     *     // body.put("amount", amount);
     *     //
     *     // HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);
     *     // ResponseEntity<String> response = restTemplate.postForEntity(
     *     //     "https://api.tosspayments.com/v1/payments/confirm",
     *     //     request, String.class);
     *
     *     // 3. 결제 결과 처리
     *     // if (response.getStatusCode().is2xxSuccessful()) {
     *     //     orderService.updatePaymentStatus(orderId, "PAID");
     *     //     return ResponseEntity.ok("결제 성공");
     *     // } else {
     *     //     return ResponseEntity.status(response.getStatusCode())
     *     //         .body("결제 실패: " + response.getBody());
     *     // }
     *
     *     return null;
     * }
     *
     * // 결제 성공 콜백
     * @GetMapping("/success")
     * public String paymentSuccess(
     *         @RequestParam String paymentKey,
     *         @RequestParam String orderId,
     *         @RequestParam Long amount,
     *         Model model) {
     *     // model.addAttribute("paymentKey", paymentKey);
     *     // model.addAttribute("orderId", orderId);
     *     // model.addAttribute("amount", amount);
     *     return "payment-success";
     * }
     *
     * // 결제 실패 콜백
     * @GetMapping("/fail")
     * public String paymentFail(
     *         @RequestParam String code,
     *         @RequestParam String message,
     *         Model model) {
     *     // model.addAttribute("errorCode", code);
     *     // model.addAttribute("errorMessage", message);
     *     return "payment-fail";
     * }
     */
}
