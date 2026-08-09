package com.willyan.publication.repository;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.willyan.publication.repository.entity.PublicationEntity;

@Repository
public interface PublicationRepository extends MongoRepository<PublicationEntity, String>{}