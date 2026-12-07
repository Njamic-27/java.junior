package hr.abysalto.hiring.api.junior.controller;

import java.util.List;
import java.util.stream.Stream;

import hr.abysalto.hiring.api.junior.dto.CreateOrderRequest;
import hr.abysalto.hiring.api.junior.dto.OrderForm;
import hr.abysalto.hiring.api.junior.dto.OrderResponse;
import hr.abysalto.hiring.api.junior.dto.OrderSearchCriteria;
import hr.abysalto.hiring.api.junior.exception.InvalidStatusTransitionException;
import hr.abysalto.hiring.api.junior.manager.BuyerManager;
import hr.abysalto.hiring.api.junior.manager.OrderManager;
import hr.abysalto.hiring.api.junior.model.OrderStatus;
import hr.abysalto.hiring.api.junior.model.PaymentOption;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Thymeleaf pages for orders. Uses the same {@link OrderManager} as the REST API.
 */
@Controller
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderViewController {
	private final OrderManager orderManager;
	private final BuyerManager buyerManager;
	private final Validator validator;

	@GetMapping
	public String list(@RequestParam(defaultValue = "DESC") Sort.Direction sort,
			@RequestParam(required = false) OrderStatus status, Model model) {
		model.addAttribute("orders", this.orderManager.search(new OrderSearchCriteria(status, null, null, null, null, null, null, null, sort)));
		model.addAttribute("sort", sort);
		model.addAttribute("status", status);
		model.addAttribute("statuses", OrderStatus.values());
		return "order/index";
	}

	@GetMapping("/new")
	public String newOrder(Model model) {
		model.addAttribute("orderForm", new OrderForm());
		return orderFormPage(model);
	}

	@PostMapping
	public String create(@ModelAttribute OrderForm orderForm, BindingResult bindingResult, Model model) {
		CreateOrderRequest request = orderForm.toRequest();
		List<String> errors = Stream.concat(
						bindingResult.getFieldErrors().stream().map(error -> error.getField() + ": invalid value"),
						this.validator.validate(request).stream().map(violation -> violation.getPropertyPath() + ": " + violation.getMessage()))
				.sorted()
				.toList();
		if (!errors.isEmpty()) {
			model.addAttribute("errors", errors);
			return orderFormPage(model);
		}
		OrderResponse order = this.orderManager.create(request);
		return "redirect:/orders/" + order.orderNr();
	}

	@GetMapping("/{orderNr}")
	public String details(@PathVariable Long orderNr, Model model) {
		OrderResponse order = this.orderManager.getByNr(orderNr);
		model.addAttribute("order", order);
		model.addAttribute("nextStatuses", order.status().nextStatuses());
		return "order/details";
	}

	@PostMapping("/{orderNr}/status")
	public String changeStatus(@PathVariable Long orderNr, @RequestParam OrderStatus status,
			RedirectAttributes redirectAttributes) {
		try {
			this.orderManager.changeStatus(orderNr, status);
			redirectAttributes.addFlashAttribute("message", "Order status changed to " + status.getLabel());
		} catch (InvalidStatusTransitionException ex) {
			redirectAttributes.addFlashAttribute("error", "Order status cannot change from "
					+ ex.getCurrentStatus().getLabel() + " to " + ex.getNewStatus().getLabel());
		}
		return "redirect:/orders/" + orderNr;
	}

	private String orderFormPage(Model model) {
		model.addAttribute("buyers", this.buyerManager.getAllBuyers());
		model.addAttribute("paymentOptions", PaymentOption.values());
		return "order/new";
	}
}
