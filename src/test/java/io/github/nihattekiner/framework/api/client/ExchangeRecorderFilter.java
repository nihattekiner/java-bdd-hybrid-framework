package io.github.nihattekiner.framework.api.client;

import java.util.regex.Pattern;
import java.util.stream.Collectors;

import io.restassured.filter.Filter;
import io.restassured.filter.FilterContext;
import io.restassured.http.Cookie;
import io.restassured.response.Response;
import io.restassured.specification.FilterableRequestSpecification;
import io.restassured.specification.FilterableResponseSpecification;

/** Records a readable, secret-masked copy of every request/response pair into {@link ApiExchangeRecorder}. */
public class ExchangeRecorderFilter implements Filter {

    private static final Pattern SECRET_FIELDS = Pattern.compile("(\"(?:token|password)\"\\s*:\\s*\")[^\"]*(\")");

    @Override
    public Response filter(FilterableRequestSpecification request,
                           FilterableResponseSpecification responseSpec,
                           FilterContext context) {
        Response response = context.next(request, responseSpec);
        ApiExchangeRecorder.record(describe(request, response));
        return response;
    }

    private static String describe(FilterableRequestSpecification request, Response response) {
        StringBuilder text = new StringBuilder();
        text.append("REQUEST  ").append(request.getMethod()).append(' ').append(request.getURI()).append('\n');
        request.getHeaders().forEach(header ->
                text.append("  ").append(header.getName()).append(": ").append(header.getValue()).append('\n'));
        if (!request.getCookies().asList().isEmpty()) {
            String cookies = request.getCookies().asList().stream()
                    .map(Cookie::getName)
                    .map(name -> name + "=***")
                    .collect(Collectors.joining("; "));
            text.append("  Cookie: ").append(cookies).append('\n');
        }
        Object body = request.getBody();
        if (body != null) {
            text.append("  Body: ").append(mask(String.valueOf(body))).append('\n');
        }

        text.append("RESPONSE ").append(response.getStatusLine())
                .append(" (").append(response.getTime()).append(" ms)\n");
        String responseBody = response.getBody().asString();
        if (responseBody != null && !responseBody.isBlank()) {
            text.append("  Body: ").append(mask(responseBody)).append('\n');
        }
        return text.toString();
    }

    private static String mask(String text) {
        return SECRET_FIELDS.matcher(text).replaceAll("$1***$2");
    }
}
