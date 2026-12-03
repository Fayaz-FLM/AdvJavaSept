package com.flm.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.image.ImageModel;
import org.springframework.ai.image.ImagePrompt;
import org.springframework.ai.image.ImageResponse;
import org.springframework.ai.openai.OpenAiImageOptions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
public class AIController {
	
	@Autowired
	ChatClient chatClient;
	
	@Autowired
	ImageModel imageModel;
	
	@GetMapping("/ai")
	@ResponseBody
	public String askAi(@RequestParam String prompt) {
		
		return chatClient
					.prompt()
					.user(prompt)
					.call()
					.content();
	}
	
	@GetMapping("/")
	public String home() {
		return "index";
	}

	@GetMapping("/image")
	public String generateImage(@RequestParam(required = false) String prompt, Model model) {

		if (prompt == null || prompt.isBlank()) {
			return "redirect:/";
		}

		OpenAiImageOptions imageOptions = OpenAiImageOptions.builder()
			.height(1024)
			.width(1024)
			.model("gpt-image-1.5")
			.n(1)
			.quality("high")
			.build();
		
		ImageResponse imageResponse = imageModel.call(new ImagePrompt(prompt, imageOptions));
		
		String imageB64Json = imageResponse.getResult().getOutput().getB64Json();
		String img = "data:image/png;base64,"+ imageB64Json;
		model.addAttribute("image", img);
		return "image";
	}

}
