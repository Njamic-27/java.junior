package hr.abysalto.hiring.api.junior.controller;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import hr.abysalto.hiring.api.junior.dto.CreateOrderRequest;
import hr.abysalto.hiring.api.junior.dto.OrderForm;
import hr.abysalto.hiring.api.junior.dto.OrderResponse;
import hr.abysalto.hiring.api.junior.dto.OrderSearchCriteria;
import hr.abysalto.hiring.api.junior.dto.OrderSummary;
import hr.abysalto.hiring.api.junior.exception.InvalidStatusTransitionException;
import hr.abysalto.hiring.api.junior.manager.BuyerManager;
import hr.abysalto.hiring.api.junior.manager.OrderManager;
import hr.abysalto.hiring.api.junior.model.OrderStatus;
import hr.abysalto.hiring.api.junior.model.PaymentOption;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Valid;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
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

	/**
	 * Range checks of the criteria belong to two fields; the page marks the upper bound as invalid.
	 */
	private static final Map<String, FilterError> RANGE_ERRORS = Map.of(
			"dateRangeValid", new FilterError("to", "Pick a date on or after the start date"),
			"totalRangeValid", new FilterError("maxTotal", "Enter an amount at least as high as the lowest total"));

	@GetMapping
	public String list(@Valid @ModelAttribute("criteria") OrderSearchCriteria criteria, BindingResult bindingResult,
			Model model) {
		Map<String, String> filterErrors = filterErrors(bindingResult);
		OrderSearchCriteria shownCriteria = criteria == null ? OrderSearchCriteria.all() : criteria;
		model.addAttribute("criteria", shownCriteria);
		model.addAttribute("filterErrors", filterErrors);
		List<OrderResponse> orders = filterErrors.isEmpty() ? this.orderManager.search(shownCriteria) : List.of();
		model.addAttribute("orders", orders);
		model.addAttribute("summary", OrderSummary.from(orders));
		model.addAttribute("statuses", OrderStatus.values());
		model.addAttribute("paymentOptions", PaymentOption.values());
		return "order/index";
	}

	@GetMapping("/new")
	public String newOrder(Model model) {
		model.addAttribute("orderForm", new OrderForm());
		return orderFormPage(model);
	}

	/**
	 * The form is validated by the rules of {@link CreateOrderRequest}, the same as the REST API.
	 * Every error is attached to the form field it belongs to, so the page can highlight it.
	 */
	@PostMapping
	public String create(@ModelAttribute OrderForm orderForm, BindingResult bindingResult, Model model) {
		CreateOrderRequest request = orderForm.toRequest();
		for (ConstraintViolation<CreateOrderRequest> violation : this.validator.validate(request)) {
			String field = orderForm.fieldOf(violation.getPropertyPath().toString());
			if (!bindingResult.hasFieldErrors(field)) {
				bindingResult.rejectValue(field, "invalid", violation.getMessage());
			}
		}
		if (bindingResult.hasErrors()) {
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
		model.addAttribute("statuses", OrderStatus.values());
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

	/**
	 * Field name -> message of every invalid filter, in a form the page can show next to the field.
	 */
	private static Map<String, String> filterErrors(BindingResult bindingResult) {
		Map<String, String> errors = new LinkedHashMap<>();
		for (FieldError error : bindingResult.getFieldErrors()) {
			FilterError filterError = RANGE_ERRORS.getOrDefault(error.getField(), new FilterError(error.getField(),
					error.isBindingFailure() ? "Enter a valid value" : error.getDefaultMessage()));
			errors.putIfAbsent(filterError.field(), filterError.message());
		}
		return errors;
	}

	private record FilterError(String field, String message) {
	}

	private String orderFormPage(Model model) {
		((OrderForm) model.getAttribute("orderForm")).keepOneItemRow();
		model.addAttribute("buyers", this.buyerManager.getAllBuyers());
		model.addAttribute("paymentOptions", PaymentOption.values());
		return "order/new";
	}
}
