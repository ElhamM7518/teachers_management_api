package com.elham.teachersmanagementapi.api.mapper;

import com.elham.teachersmanagementapi.api.dto.GradingItemRequest;
import com.elham.teachersmanagementapi.api.dto.GradingItemResponse;
import com.elham.teachersmanagementapi.api.dto.GradingTitleRequest;
import com.elham.teachersmanagementapi.api.dto.GradingTitleResponse;
import com.elham.teachersmanagementapi.domain.entity.GradingItem;
import com.elham.teachersmanagementapi.domain.entity.GradingTitle;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface GradingMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "schoolClass", ignore = true)
    @Mapping(target = "gradingItems", ignore = true)
    GradingTitle toTitleEntity(GradingTitleRequest request);

    @Mapping(target = "classId", source = "schoolClass.id")
    GradingTitleResponse toTitleResponse(GradingTitle title);

    List<GradingTitleResponse> toTitleResponseList(List<GradingTitle> titles);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "schoolClass", ignore = true)
    @Mapping(target = "gradingItems", ignore = true)
    void updateTitleEntity(GradingTitleRequest request, @MappingTarget GradingTitle title);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "gradingTitle", ignore = true)
    GradingItem toItemEntity(GradingItemRequest request);

    @Mapping(target = "gradingTitleId", source = "gradingTitle.id")
    GradingItemResponse toItemResponse(GradingItem item);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "gradingTitle", ignore = true)
    void updateItemEntity(GradingItemRequest request, @MappingTarget GradingItem item);
}
