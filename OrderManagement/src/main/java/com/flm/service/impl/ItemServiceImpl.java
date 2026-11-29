package com.flm.service.impl;

import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.flm.dao.ItemRepository;
import com.flm.dto.ItemRequestDTO;
import com.flm.dto.ItemResponseDTO;
import com.flm.dto.UpdateItemRequestDTO;
import com.flm.exceptions.ItemNotFoundException;
import com.flm.model.Item;
import com.flm.service.ItemService;

@Service
public class ItemServiceImpl implements ItemService{
	
	private static final Logger logger = LoggerFactory.getLogger(ItemServiceImpl.class);
	
	@Autowired
	ItemRepository itemRepository;

	@Override
	public ItemResponseDTO saveItem(ItemRequestDTO itemRequestDTO) {
		
		logger.trace("Entered into save Item method in Item Service Impl");
		
		logger.debug("Received Item Request DTO at service : {}", itemRequestDTO);
		
		logger.trace("Building Item entitiy from Item Request DTO");
		Item item = new Item();
		item.setItemName(itemRequestDTO.getItemName());
		item.setCategory(itemRequestDTO.getCategory());
		item.setBrand(itemRequestDTO.getBrand());
		item.setPrice(itemRequestDTO.getPrice());
		item.setQuantity(itemRequestDTO.getQuantity());
		item.setDiscount(itemRequestDTO.getDiscount());
		item.setRating(0);
		logger.trace("Finished builiding Item entity object");
		
		logger.debug("Prepaered Item Entity : {}", item);
		
		logger.trace("Starting to save Item into Database");
		Item savedItem = itemRepository.save(item);
		
		logger.info("Succesfully saved into DB , Item : {}", savedItem);
		logger.trace("Finished saving item into database");
		
		logger.trace("Building Item response DTO object from Item entity");
		ItemResponseDTO itemResponseDTO = new ItemResponseDTO();
		itemResponseDTO.setItemId(savedItem.getItemId());
		itemResponseDTO.setItemName(savedItem.getItemName());
		itemResponseDTO.setBrand(savedItem.getBrand());
		itemResponseDTO.setCategory(savedItem.getCategory());
		itemResponseDTO.setDiscount(savedItem.getDiscount());
		itemResponseDTO.setQuantity(savedItem.getQuantity());
		itemResponseDTO.setPrice(savedItem.getPrice());
		itemResponseDTO.setRating(savedItem.getRating());
		logger.trace("Finished builiding Item response dto object");
		logger.debug("Built repsonse dto from saved item : {}", itemResponseDTO);
		logger.trace("retruning back from item service impl");
		return itemResponseDTO;
	}

	@Override
	public ItemResponseDTO getItemById(long id) {
		
		Item item = itemRepository.findById(id)
						.orElseThrow(() -> new ItemNotFoundException("Item Not Found with Id : " + id));
		
		ItemResponseDTO itemResponseDTO = new ItemResponseDTO();
		
		BeanUtils.copyProperties(item, itemResponseDTO);
		
		return itemResponseDTO;
	}

	@Override
	public List<ItemResponseDTO> getAllItems() {
		
		List<Item> list = itemRepository.findAll();
		
		List<ItemResponseDTO> items = new ArrayList<ItemResponseDTO>();
		
		for(Item item : list) {
			
			ItemResponseDTO itemResponseDTO = new ItemResponseDTO();
			
			BeanUtils.copyProperties(item, itemResponseDTO);
			
			items.add(itemResponseDTO);
		}
		return items;
	}

	@Override
	public ItemResponseDTO updateItem(long id, UpdateItemRequestDTO itemRequestDTO) {
		
		Item item = itemRepository.findById(id).get();
		
		BeanUtils.copyProperties(itemRequestDTO, item);
		
		Item savedItem = itemRepository.save(item);
		
		ItemResponseDTO itemResponseDTO = new ItemResponseDTO();
		
		BeanUtils.copyProperties(savedItem, itemResponseDTO);
		
		return itemResponseDTO;
	}

	@Override
	public void deleteItemById(long id) {
		itemRepository.deleteById(id);
	}

	@Override
	public ItemResponseDTO updateRating(long itemId, double rating) {
		itemRepository.updateRating(itemId, rating);
		
		ItemResponseDTO itemResponseDTO = getItemById(itemId);
		
		return itemResponseDTO;
	}

}
