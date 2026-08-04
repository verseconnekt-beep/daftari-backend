package com.dennis.pesa.api;

import org.springframework.core.MethodParameter;
import org.springframework.data.domain.Page;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.http.server.ServletServerHttpResponse;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice;

@ControllerAdvice(annotations = {RestController.class, Controller.class})
public class ApiResponseAdvice implements ResponseBodyAdvice<Object> {

    @Override
    public boolean supports(MethodParameter returnType, Class<? extends HttpMessageConverter<?>> converterType) {
        return true;
    }

    @Override
    public Object beforeBodyWrite(
            Object body,
            MethodParameter returnType,
            MediaType selectedContentType,
            Class<? extends HttpMessageConverter<?>> selectedConverterType,
            ServerHttpRequest request,
            ServerHttpResponse response
    ) {
        String path = request.getURI().getPath();
        if (path.startsWith("/api/auth") || path.startsWith("/api/v1/sms")) {
            return body;
        }

        if (body instanceof ApiSuccessResponse || body instanceof ApiErrorResponse || body instanceof String) {
            return body;
        }

        int statusCode = resolveStatus(response);

        if (body instanceof Page<?> page) {
            return ApiSuccessResponse.builder()
                    .statusCode(statusCode)
                    .message("Success")
                    .data(page.getContent())
                    .meta(PageMeta.builder()
                            .page(page.getNumber())
                            .size(page.getSize())
                            .totalElements(page.getTotalElements())
                            .totalPages(page.getTotalPages())
                            .last(page.isLast())
                            .build())
                    .build();
        }

        return ApiSuccessResponse.builder()
                .statusCode(statusCode)
                .message("Success")
                .data(body)
                .build();
    }

    private int resolveStatus(ServerHttpResponse response) {
        if (response instanceof ServletServerHttpResponse servletServerHttpResponse) {
            return servletServerHttpResponse.getServletResponse().getStatus();
        }
        return 200;
    }
}
