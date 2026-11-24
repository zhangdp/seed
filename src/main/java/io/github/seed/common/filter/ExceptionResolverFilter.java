package io.github.seed.common.filter;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.servlet.filter.OrderedFilter;
import org.springframework.core.Ordered;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.HandlerExceptionResolver;

import java.io.IOException;

/**
 * 2024/7/4 异常过滤器，捕获所有filter产生的异常，委托给spring 全局异常处理器处理，从而响应特定格式内容
 *
 * @author zhangdp
 * @since 1.0.0
 */
@RequiredArgsConstructor
@Slf4j
public class ExceptionResolverFilter extends OncePerRequestFilter implements OrderedFilter {

    private final HandlerExceptionResolver handlerExceptionResolver;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        try {
            filterChain.doFilter(request, response);
        } catch (Exception e) {
            log.debug("ExceptionResolverFilter: {}", request.getRequestURI());
            if (response.isCommitted()) {
                throw e;
            }
            // 委托给全局异常处理器
            if (handlerExceptionResolver.resolveException(request, response, null, e) == null) {
                throw e;
            }
        }
    }

    @Override
    public int getOrder() {
        // 最高执行顺序，在编码filter之后但在所有filter之前
        return Ordered.HIGHEST_PRECEDENCE + 1;
    }
}
