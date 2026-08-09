package com.willyan.publication.client;

import java.util.List;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.willyan.publication.domain.Comment;

@FeignClient(name = "CommentClient", url = "${client.comments.url}")
public interface CommentClient {
	
	@GetMapping("/comments/{publicationId}")
	List<Comment> getComments( @PathVariable("publicationId") String publicationId);
}