package com.interswitch.gateway.service;

@Service
@RequiredArgsConstructor
public class RequestHashServiceImpl
        implements RequestHashService {

    private final ObjectMapper mapper;

    @Override
    public String hash(Object request) {

        try {

            String payload =
                    mapper.writeValueAsString(request);

            return DigestUtils.sha256Hex(payload);

        } catch (Exception ex) {

            throw new RuntimeException(ex);
        }
    }
}