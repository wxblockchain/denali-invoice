package com.wxbc.denali.invoice;

import io.micrometer.core.instrument.MeterRegistry;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.actuate.autoconfigure.metrics.MeterRegistryCustomizer;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.web.servlet.ServletComponentScan;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.scheduling.annotation.EnableAsync;
import springfox.bean.validators.configuration.BeanValidatorPluginsConfiguration;
import springfox.documentation.builders.ApiInfoBuilder;
import springfox.documentation.builders.ParameterBuilder;
import springfox.documentation.builders.PathSelectors;
import springfox.documentation.builders.RequestHandlerSelectors;
import springfox.documentation.schema.ModelRef;
import springfox.documentation.service.ApiInfo;
import springfox.documentation.spi.DocumentationType;
import springfox.documentation.spring.web.plugins.Docket;
import springfox.documentation.swagger2.annotations.EnableSwagger2;

import java.util.Collections;

@EnableConfigurationProperties
@EnableAsync
@Configuration
@SpringBootApplication
@MapperScan(basePackages = "com.wxbc.denali.invoice")
@ServletComponentScan
public class InvoiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(InvoiceApplication.class, args);
	}

}


@Configuration
@EnableSwagger2
@Import(BeanValidatorPluginsConfiguration.class)
class Swagger2 {
	@Bean
	public Docket createRestApi() {
		ParameterBuilder builder = new ParameterBuilder();
		builder.name("X-Test-Email").description("Test User Email").modelRef(new ModelRef("String")).parameterType("header");
		return new Docket(DocumentationType.SWAGGER_2)
				.groupName("denali-invoice")
				.apiInfo(apiInfo()).select().apis(RequestHandlerSelectors
				.basePackage("com.wxbc")).paths(PathSelectors.any()).build().globalOperationParameters(Collections.singletonList(builder.build()));
	}

	private ApiInfo apiInfo() {
		return new ApiInfoBuilder().title("denali-invoiced平台端").description("denali-invoiced可以直接访问的接口")
				.version("0.1.0")
				.build();
	}

	@Bean
	MeterRegistryCustomizer<MeterRegistry> configure(@Value("${spring.application.name}") String applicationName){
		return registry -> registry.config().commonTags("application", applicationName);
	}

}
