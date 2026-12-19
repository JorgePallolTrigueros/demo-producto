package com.producto.demo.service.notification;

import com.producto.demo.dto.CampaignResponseDto;
import java.util.List;

@FunctionalInterface
public interface CampaingApiService {
    List<CampaignResponseDto> getCampaignByUserId(String userId);
}
