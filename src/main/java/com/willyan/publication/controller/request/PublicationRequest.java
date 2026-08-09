package com.willyan.publication.controller.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PublicationRequest {
	
	@NotBlank(message = "O title é obrigatório")
	private String title;
	
	private String imageUrl;
	
	@NotBlank(message = "O text é obrigatório")
	private String text;
}