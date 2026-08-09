package com.willyan.publication.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.willyan.publication.client.CommentClient;
import com.willyan.publication.domain.Publication;
import com.willyan.publication.exceptions.FallbackException;
import com.willyan.publication.mapper.PublicationMapper;
import com.willyan.publication.repository.PublicationRepository;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class PublicationService {

	private final PublicationRepository publicationRepository;
	private final PublicationMapper publicationMapper;
	private final CommentService commentService;

	PublicationService(PublicationRepository publicationRepository, PublicationMapper publicationMapper,
			CommentService commentService) {
		this.publicationRepository = publicationRepository;
		this.publicationMapper = publicationMapper;
		this.commentService = commentService;
	}

	public void insert(Publication publication) {
		var publicationEntity = publicationMapper.toPublicationEntity(publication);
		publicationRepository.save(publicationEntity);
	}

	public List<Publication> findAll() {
		var publications = publicationRepository.findAll();
		return publications.stream().map(publicationMapper::toPublication).toList();
	}

	public Publication findById(String id) {
		var publication = publicationRepository.findById(id).map(publicationMapper::toPublication)
				.orElseThrow(RuntimeException::new);
		
		publication.setComments(commentService.getComments(id));
		return publication;
	}
}
