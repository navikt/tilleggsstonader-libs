package no.nav.tilleggsstonader.libs.http.config

import no.nav.tilleggsstonader.libs.http.client.RetryOAuth2HttpClient
import no.nav.tilleggsstonader.libs.http.interceptor.ConsumerIdClientInterceptor
import no.nav.tilleggsstonader.libs.http.interceptor.MdcValuesPropagatingClientInterceptor
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.boot.http.client.ClientHttpRequestFactoryBuilder
import org.springframework.boot.http.client.HttpClientSettings
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.Import
import org.springframework.context.annotation.Primary
import org.springframework.http.converter.json.JacksonJsonHttpMessageConverter
import org.springframework.web.client.RestClient
import tools.jackson.module.kotlin.jsonMapper

@Configuration
@Import(
    ConsumerIdClientInterceptor::class,
    MdcValuesPropagatingClientInterceptor::class,
)
@EnableConfigurationProperties(HttpClientProperties::class)
class OAuth2HttpClientConfiguration(
    private val httpClientProperties: HttpClientProperties,
) {
    @Primary
    @Bean
    fun oAuth2HttpClient(
        restClientBuilder: RestClient.Builder,
        consumerIdClientInterceptor: ConsumerIdClientInterceptor,
        mdcValuesPropagatingClientInterceptor: MdcValuesPropagatingClientInterceptor,
    ): RetryOAuth2HttpClient {
        val clientHttpRequestFactorySettings =
            HttpClientSettings
                .defaults()
                .withConnectTimeout(httpClientProperties.oauth2ConnectTimeout)
                .withReadTimeout(httpClientProperties.oauth2ReadTimeout)
        val requestFactory = ClientHttpRequestFactoryBuilder.detect().build(clientHttpRequestFactorySettings)
        val restClient =
            restClientBuilder
                .requestFactory(requestFactory)
                .requestInterceptor(consumerIdClientInterceptor)
                .requestInterceptor(mdcValuesPropagatingClientInterceptor)
                .configureMessageConverters {
                    it.withJsonConverter(
                        // Default JsonMapper uten KotlinPropertyNameAsImplicitName
                        JacksonJsonHttpMessageConverter(jsonMapper()),
                    )
                }.build()
        return RetryOAuth2HttpClient(restClient)
    }
}
