package com.willyan.publication.mapper;

import com.willyan.publication.controller.request.PublicationRequest;
import com.willyan.publication.domain.Publication;
import com.willyan.publication.repository.entity.PublicationEntity;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-08-09T01:05:42-0300",
    comments = "version: 1.6.3, compiler: Eclipse JDT (IDE) 3.46.0.v20260528-0407, environment: Java 25.0.3 (Eclipse Adoptium)"
)
@Component
public class PublicationMapperImpl implements PublicationMapper {

    @Override
    public PublicationEntity toPublicationEntity(Publication publication) {
        if ( publication == null ) {
            return null;
        }

        PublicationEntity publicationEntity = new PublicationEntity();

        publicationEntity.setId( publication.getId() );
        publicationEntity.setImageUrl( publication.getImageUrl() );
        publicationEntity.setText( publication.getText() );
        publicationEntity.setTitle( publication.getTitle() );

        return publicationEntity;
    }

    @Override
    public Publication toPublication(PublicationEntity publicationEntity) {
        if ( publicationEntity == null ) {
            return null;
        }

        Publication publication = new Publication();

        publication.setId( publicationEntity.getId() );
        publication.setImageUrl( publicationEntity.getImageUrl() );
        publication.setText( publicationEntity.getText() );
        publication.setTitle( publicationEntity.getTitle() );

        return publication;
    }

    @Override
    public Publication toPublication(PublicationRequest publicationRequest) {
        if ( publicationRequest == null ) {
            return null;
        }

        Publication publication = new Publication();

        publication.setImageUrl( publicationRequest.getImageUrl() );
        publication.setText( publicationRequest.getText() );
        publication.setTitle( publicationRequest.getTitle() );

        return publication;
    }
}
