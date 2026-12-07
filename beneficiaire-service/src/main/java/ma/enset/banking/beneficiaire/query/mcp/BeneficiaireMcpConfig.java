package ma.enset.banking.beneficiaire.query.mcp;

import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BeneficiaireMcpConfig {

    @Bean
    public ToolCallbackProvider beneficiaireToolCallbackProvider(BeneficiaireMcpTools beneficiaireMcpTools) {
        return MethodToolCallbackProvider.builder()
                .toolObjects(beneficiaireMcpTools)
                .build();
    }
}
