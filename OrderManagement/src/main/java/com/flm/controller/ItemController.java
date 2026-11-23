package com.flm.controller;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.flm.dto.ItemRequestDTO;
import com.flm.dto.ItemResponseDTO;
import com.flm.dto.UpdateItemRequestDTO;
import com.flm.service.ItemService;

import io.micrometer.core.annotation.Counted;
import io.micrometer.core.annotation.Timed;

@RestController
@RequestMapping("/items")
public class ItemController {
	
	private static final Logger logger = LoggerFactory.getLogger(ItemController.class);
	
	@Autowired
	ItemService itemService;
	
	@PostMapping("/add")
	public ResponseEntity<ItemResponseDTO> addItem(@RequestBody ItemRequestDTO item) {
		
		logger.trace("Request Received at Item Controller");
		
		logger.debug("Item Controller received item : {}" , item);
		
		logger.trace("Sending request to ItemService class");
		ItemResponseDTO itemResponseDTO = itemService.saveItem(item);
		logger.trace("Response received from Item Service");
		logger.info("Returning the saved item's DTO form controller : {}", itemResponseDTO);
		logger.trace("Returning from Item Controller");
		return new ResponseEntity<>(itemResponseDTO, HttpStatus.CREATED);
	}
	
	@GetMapping("/{id}")
	public ResponseEntity<ItemResponseDTO> getItemById(@PathVariable long id) {
		ItemResponseDTO itemResponseDTO = itemService.getItemById(id);
		return new ResponseEntity<>(itemResponseDTO, HttpStatus.OK);
	}
	
	@GetMapping
	@Timed(value = "item.get.time")
	@Counted(value = "item.get.count")
	public ResponseEntity<List<ItemResponseDTO>> getAllItems(){
		List<ItemResponseDTO> allItems = itemService.getAllItems();
		
		return ResponseEntity.ok(allItems);
	}
	
	@PutMapping("/update/{id}")
	public ItemResponseDTO updateItem(@PathVariable long id, @RequestBody UpdateItemRequestDTO itemRequestDTO) {
		return itemService.updateItem(id, itemRequestDTO);
	}
	
	@DeleteMapping("/delete/{id}")
	public ResponseEntity<Void> deleteItemById(@PathVariable long id) {
		
		itemService.deleteItemById(id);
		return new ResponseEntity<>(HttpStatus.NO_CONTENT);
	}
	
	@GetMapping("/rating")
	public ResponseEntity<ItemResponseDTO> updateRating(@RequestParam(name = "itemId") long itemId, @RequestParam(name = "rating") double rating){
		ItemResponseDTO itemResponseDTO = itemService.updateRating(itemId, rating);
		
		return new ResponseEntity<>(itemResponseDTO, HttpStatus.OK);
	}

}
