package hr.abysalto.hiring.api.junior.controller;

import java.net.URI;
import java.util.List;

import hr.abysalto.hiring.api.junior.dto.CreateOrderRequest;
import hr.abysalto.hiring.api.junior.dto.OrderResponse;
import hr.abysalto.hiring.api.junior.dto.OrderSearchCriteria;
import hr.abysalto.hiring.api.junior.dto.UpdateOrderStatusRequest;
import hr.abysalto.hiring.api.junior.manager.OrderManager;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@Tag(name = "Orders", description = "for handling restaurant orders")
@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderRestController {
	private final OrderManager orderManager;

	@Operation(summary = "Create a new order", responses = {
			@ApiResponse(description = "Created", responseCode = "201"),
			@ApiResponse(description = "Invalid request", responseCode = "400"),
			@ApiResponse(description = "Buyer not found", responseCode = "404") })
	@PostMapping
	public ResponseEntity<OrderResponse> create(@Valid @RequestBody CreateOrderRequest request) {
		OrderResponse order = this.orderManager.create(request);
		URI location = ServletUriComponentsBuilder.fromCurrentRequest()
				.path("/{orderNr}")
				.buildAndExpand(order.orderNr())
				.toUri();
		return ResponseEntity.created(location).body(order);
	}

	@Operation(summary = "Get orders, optionally filtered, sorted by any column (by default highest total first)",
			description = "Every filter is optional and filters can be combined. "
					+ "sortBy is one of NUMBER, TIME, BUYER, STATUS, PAYMENT, ITEMS, TOTAL.",
			responses = {
			@ApiResponse(description = "Success", responseCode = "200"),
			@ApiResponse(description = "Invalid filter or sort parameter", responseCode = "400") })
	@GetMapping
	public List<OrderResponse> getAll(@Valid @ParameterObject OrderSearchCriteria criteria) {
		return this.orderManager.search(criteria);
	}

	@Operation(summary = "Get an order by its number", responses = {
			@ApiResponse(description = "Success", responseCode = "200"),
			@ApiResponse(description = "Order not found", responseCode = "404") })
	@GetMapping("/{orderNr}")
	public OrderResponse getByNr(@PathVariable Long orderNr) {
		return this.orderManager.getByNr(orderNr);
	}

	@Operation(summary = "Change the status of an order",
			description = "Statuses move forward one step at a time: WAITING_FOR_CONFIRMATION -> PREPARING -> DONE",
			responses = {
			@ApiResponse(description = "Success", responseCode = "200"),
			@ApiResponse(description = "Missing or unknown status", responseCode = "400"),
			@ApiResponse(description = "Order not found", responseCode = "404"),
			@ApiResponse(description = "Status change not allowed", responseCode = "409") })
	@PatchMapping("/{orderNr}/status")
	public OrderResponse changeStatus(@PathVariable Long orderNr, @Valid @RequestBody UpdateOrderStatusRequest request) {
		return this.orderManager.changeStatus(orderNr, request.status());
	}
}
