package cn.lightr.fileupload.config;

import com.amazonaws.ClientConfiguration;
import com.amazonaws.Protocol;
import com.amazonaws.auth.AWSCredentials;
import com.amazonaws.auth.AWSStaticCredentialsProvider;
import com.amazonaws.auth.BasicAWSCredentials;
import com.amazonaws.client.builder.AwsClientBuilder;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.AmazonS3ClientBuilder;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author Lightr
 * @date 2024/10/3
 * @Description AWS存储
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "s3")
public class AWSS3Config {
    private String endpoint;
    private String accessKey;
    private String secretKey;
    private String bucketName;
    private String maxConnections;

    @Bean
    public AmazonS3 getS3Client() {
        ClientConfiguration config = new ClientConfiguration();
        config.setProtocol(Protocol.HTTP);
        // http 连接数量 默认50
        if (maxConnections != null) {
            config.setMaxConnections(Integer.parseInt(maxConnections));
        }
        // 访问凭证
        if (accessKey==null || secretKey == null){
            throw new RuntimeException("accessKey or secretKey is null");
        }
        AWSCredentials credentials = new BasicAWSCredentials(accessKey, secretKey);
        AwsClientBuilder.EndpointConfiguration end_point = new AwsClientBuilder.EndpointConfiguration(endpoint, "");
        AmazonS3 s3client = AmazonS3ClientBuilder.standard()
                .withCredentials(new AWSStaticCredentialsProvider(credentials))
                .withClientConfiguration(config)
                .withEndpointConfiguration(end_point)
                .withPathStyleAccessEnabled(true)
                .build();
        return s3client;
    }


}
