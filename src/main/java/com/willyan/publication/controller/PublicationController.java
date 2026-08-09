package com.willyan.publication.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.willyan.publication.controller.request.PublicationRequest;
import com.willyan.publication.domain.Publication;
import com.willyan.publication.mapper.PublicationMapper;
import com.willyan.publication.service.PublicationService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/publications")
public class PublicationController {
	
	private final PublicationService publicationService;
	private final PublicationMapper publicationMapper;

	public PublicationController(PublicationService publicationService, PublicationMapper publicationMapper) {
		this.publicationService = publicationService;
		this.publicationMapper = publicationMapper;
	}
	
	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public void insert(@Valid @RequestBody PublicationRequest publicationRequest) {
		publicationService.insert(publicationMapper.toPublication(publicationRequest));
	}
	
	@GetMapping
	@ResponseStatus(HttpStatus.OK)
	public List<Publication> findAll() {
		return publicationService.findAll();
	}
	
	@GetMapping("/{id}")
	@ResponseStatus(HttpStatus.OK)
	public Publication findById(@PathVariable("id") String id) {
		return publicationService.findById(id);
	}
	
}