package hr.abysalto.hiring.api.junior.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.springframework.data.annotation.Id;

@Data
public class Buyer {
	@Id
	private Long buyerId;
	@NotBlank
	@Size(max = 100)
	private String firstName;
	@NotBlank
	@Size(max = 100)
	private String lastName;
	@Size(max = 100)
	private String title;

	public String fullName() {
		return this.firstName + " " + this.lastName;
	}
}
