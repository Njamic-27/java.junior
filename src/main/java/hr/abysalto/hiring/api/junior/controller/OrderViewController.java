package hr.abysalto.hiring.api.junior.controller;

import hr.abysalto.hiring.api.junior.manager.OrderManager;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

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
}
