package hr.abysalto.hiring.api.junior.controller;

import hr.abysalto.hiring.api.junior.exception.BuyerHasOrdersException;
import hr.abysalto.hiring.api.junior.manager.BuyerManager;
import hr.abysalto.hiring.api.junior.model.Buyer;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Tag(name = "Buyers", description = "for handling buyers")
@RequestMapping("buyer")
@Controller
@RequiredArgsConstructor
public class BuyerController {
	private final BuyerManager buyerManager;

	@Operation(summary = "Get all buyers", responses = {
			@ApiResponse(description = "Success", responseCode = "200", content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = Buyer.class)))) })
	@GetMapping("/list")
	public ResponseEntity<Iterable<Buyer>> list() {
		return ResponseEntity.ok(this.buyerManager.getAllBuyers());
	}

	@GetMapping("/")
	public String viewHomePage(Model model) {
		model.addAttribute("buyerList", this.buyerManager.getAllBuyers());
		return "buyer/index";
	}

	@GetMapping("/addnew")
	public String addNewBuyer(Model model) {
		Buyer buyer = new Buyer();
		model.addAttribute("buyer", buyer);
		return "buyer/form";
	}

	@PostMapping("/save")
	public String saveBuyer(@Valid @ModelAttribute("buyer") Buyer buyer, BindingResult bindingResult,
			RedirectAttributes redirectAttributes) {
		if (bindingResult.hasErrors()) {
			return "buyer/form";
		}
		this.buyerManager.save(buyer);
		redirectAttributes.addFlashAttribute("message", "Buyer " + buyer.fullName() + " saved");
		return "redirect:/buyer/";
	}

	@GetMapping("/showFormForUpdate/{id}")
	public String updateForm(@PathVariable(value = "id") long id, Model model) {
		Buyer buyer = this.buyerManager.getById(id);
		model.addAttribute("buyer", buyer);
		return "buyer/form";
	}

	@PostMapping("/deleteBuyer/{id}")
	public String deleteById(@PathVariable(value = "id") long id, RedirectAttributes redirectAttributes) {
		try {
			this.buyerManager.deleteById(id);
			redirectAttributes.addFlashAttribute("message", "Buyer deleted");
		} catch (BuyerHasOrdersException ex) {
			redirectAttributes.addFlashAttribute("error", ex.getMessage());
		}
		return "redirect:/buyer/";
	}

}
