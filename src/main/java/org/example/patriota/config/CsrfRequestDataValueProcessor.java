package org.example.patriota.config;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.support.RequestDataValueProcessor;

import java.util.Collections;
import java.util.Map;

@Component("requestDataValueProcessor")
public class CsrfRequestDataValueProcessor implements RequestDataValueProcessor {
    @Override public String processAction(HttpServletRequest request, String action, String method) { return action; }
    @Override public String processFormFieldValue(HttpServletRequest request, String name, String value, String type) { return value; }
    @Override public String processUrl(HttpServletRequest request, String url) { return url; }
    @Override public Map<String, String> getExtraHiddenFields(HttpServletRequest request) {
        Object token = request.getAttribute(CsrfProtectionInterceptor.REQUEST_ATTRIBUTE);
        return token instanceof String ? Map.of("_csrf", (String) token) : Collections.emptyMap();
    }
}
