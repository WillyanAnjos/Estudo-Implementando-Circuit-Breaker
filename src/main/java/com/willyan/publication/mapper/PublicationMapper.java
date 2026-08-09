package com.willyan.publication.mapper;

import org.mapstruct.Mapper;

import com.willyan.publication.controller.request.PublicationRequest;
import com.willyan.publication.domain.Publication;
import com.willyan.publication.repository.entity.PublicationEntity;

@Mapper(componentModel = "spring")
public interface PublicationMapper {
	
	PublicationEntity toPublicationEntity(Publication publication);
	Publication toPublication(PublicationEntity publicationEntity);
	Publication toPublication(PublicationRequest publicationRequest);
}
