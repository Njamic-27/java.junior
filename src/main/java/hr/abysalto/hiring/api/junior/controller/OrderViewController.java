package hr.abysalto.hiring.api.junior.controller;

import hr.abysalto.hiring.api.junior.dto.OrderResponse;
import hr.abysalto.hiring.api.junior.exception.InvalidStatusTransitionException;
import hr.abysalto.hiring.api.junior.manager.OrderManager;
import hr.abysalto.hiring.api.junior.model.OrderStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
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

	@GetMapping
	public String list(@RequestParam(defaultValue = "DESC") Sort.Direction sort, Model model) {
		model.addAttribute("orders", this.orderManager.getAllSortedByTotal(sort));
		model.addAttribute("sort", sort);
		return "order/index";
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
			redirectAttributes.addFlashAttribute("message", "Order status changed to " + status);
		} catch (InvalidStatusTransitionException ex) {
			redirectAttributes.addFlashAttribute("error", ex.getMessage());
		}
		return "redirect:/orders/" + orderNr;
	}
}
