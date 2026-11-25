package pl.beerclub.beer_club.config;

import com.vaadin.flow.spring.RootMappedCondition;
import com.vaadin.flow.spring.SpringBootAutoConfiguration;
import com.vaadin.flow.spring.SpringServlet;
import com.vaadin.flow.spring.VaadinConfigurationProperties;
import com.vaadin.flow.spring.annotation.EnableVaadin;
import jakarta.servlet.MultipartConfigElement;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableVaadin
@EnableConfigurationProperties(VaadinConfigurationProperties.class)
public class VaadinConfig {

    @Bean
    @ConditionalOnMissingBean(name = "servletRegistrationBean")
    public ServletRegistrationBean<SpringServlet> servletRegistrationBean(
            ApplicationContext context,
            ObjectProvider<MultipartConfigElement> multipartConfig,
            VaadinConfigurationProperties properties) {
        boolean isRootMapping = RootMappedCondition.isRootMapping(properties.getUrlMapping());
        SpringServlet servlet = new SpringServlet(context, isRootMapping);
        return SpringBootAutoConfiguration.configureServletRegistrationBean(multipartConfig, properties, servlet);
    }
}
