package com.lbedv.notification.service.impl;

import com.lbedv.notification.dto.order.OrderConfirmation;
import com.lbedv.notification.dto.payment.PaymentConfirmation;
import com.lbedv.notification.service.EmailService;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender mailSender;
    private final SpringTemplateEngine templateEngine;

    @Override
    @Async
    public void sendPaymentSuccessEmail(PaymentConfirmation paymentConfirmation) throws MessagingException {
        log.info("Sending payment confirmation email to {}", paymentConfirmation.customerEmail());
        
        MimeMessage mimeMessage = mailSender.createMimeMessage();
        MimeMessageHelper messageHelper = new MimeMessageHelper(mimeMessage, MimeMessageHelper.MULTIPART_MODE_MIXED_RELATED, StandardCharsets.UTF_8.name());

        Map<String, Object> variables = new HashMap<>();
        variables.put("customerName", paymentConfirmation.customerFirstname() + " " + paymentConfirmation.customerLastname());
        variables.put("amount", paymentConfirmation.amount());
        variables.put("orderReference", paymentConfirmation.orderReference());

        Context context = new Context();
        context.setVariables(variables);
        
        messageHelper.setSubject("Payment Confirmation");
        messageHelper.setFrom("ecommerce@lbedv.com");
        messageHelper.setTo(paymentConfirmation.customerEmail());

        String htmlTemplate = templateEngine.process("payment-confirmation", context);
        messageHelper.setText(htmlTemplate, true);

        mailSender.send(mimeMessage);
        log.info("Payment confirmation email successfully sent to {}", paymentConfirmation.customerEmail());
    }

    @Override
    @Async
    public void sendOrderConfirmationEmail(OrderConfirmation orderConfirmation) throws MessagingException {
        log.info("Sending order confirmation email to {}", orderConfirmation.customer().email());
        
        MimeMessage mimeMessage = mailSender.createMimeMessage();
        MimeMessageHelper messageHelper = new MimeMessageHelper(mimeMessage, MimeMessageHelper.MULTIPART_MODE_MIXED_RELATED, StandardCharsets.UTF_8.name());

        Map<String, Object> variables = new HashMap<>();
        variables.put("customerName", orderConfirmation.customer().firstName() + " " + orderConfirmation.customer().lastName());
        variables.put("totalAmount", orderConfirmation.orderAmount());
        variables.put("orderReference", orderConfirmation.orderReference());
        variables.put("products", orderConfirmation.products());

        Context context = new Context();
        context.setVariables(variables);

        messageHelper.setSubject("Order Confirmation");
        messageHelper.setFrom("ecommerce@lbedv.com");
        messageHelper.setTo(orderConfirmation.customer().email());

        String htmlTemplate = templateEngine.process("order-confirmation", context);
        messageHelper.setText(htmlTemplate, true);

        mailSender.send(mimeMessage);
        log.info("Order confirmation email successfully sent to {}", orderConfirmation.customer().email());
    }
}
