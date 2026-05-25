package com.sellerdashboard.service;

import com.sellerdashboard.exception.ApiException;
import com.sellerdashboard.mapper.ApiClientMapper;
import com.sellerdashboard.model.ApiClient;
import com.sellerdashboard.repository.ApiClientRepository;
import com.sellerdashboard.model.ApiClientCreateRequest;
import com.sellerdashboard.model.ApiClientCreatedResponse;
import com.sellerdashboard.model.ApiScope;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ApiClientServiceTest {

    @Mock
    private ApiClientRepository apiClientRepository;
    @Mock
    private ApiClientMapper apiClientMapper;
    @Mock
    private PasswordEncoder passwordEncoder;
    @InjectMocks
    private ApiClientService apiClientService;

    @Test
    void createRequiresAtLeastOneScope() {
        ApiClientCreateRequest request = new ApiClientCreateRequest();
        request.setName("Client");
        request.setScopes(List.of());

        assertThatThrownBy(() -> apiClientService.create(1001L, request))
                .isInstanceOf(ApiException.class);
    }

    @Test
    void createStoresHashedSecretAndReturnsPlainSecretOnce() {
        ApiClientCreateRequest request = new ApiClientCreateRequest();
        request.setName("Integration");
        request.setScopes(List.of(ApiScope.BUYER_MESSAGING));

        when(passwordEncoder.encode(any())).thenReturn("hashed-secret");
        when(apiClientRepository.save(any())).thenAnswer(inv -> {
            ApiClient c = inv.getArgument(0);
            c.setId(1L);
            return c;
        });
        ApiClientCreatedResponse mapped = new ApiClientCreatedResponse();
        mapped.setClientKey("sk_test");
        when(apiClientMapper.toCreatedResponse(any())).thenReturn(mapped);

        ApiClientCreatedResponse response = apiClientService.create(1001L, request);

        assertThat(response.getClientSecret()).isNotBlank();
        ArgumentCaptor<ApiClient> captor = ArgumentCaptor.forClass(ApiClient.class);
        verify(apiClientRepository).save(captor.capture());
        assertThat(captor.getValue().getClientSecretHash()).isEqualTo("hashed-secret");
        assertThat(captor.getValue().getScopes()).isEqualTo("BUYER_MESSAGING");
    }
}
