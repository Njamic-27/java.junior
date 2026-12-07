package hr.abysalto.hiring.api.junior.dto;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;

/**
 * Columns the order list can be sorted by, each with the direction used when it is first chosen:
 * newest, largest and highest values first, names and statuses from A to Z.
 */
@Getter
@RequiredArgsConstructor
public enum OrderSortField {
	NUMBER(Sort.Direction.DESC),
	TIME(Sort.Direction.DESC),
	BUYER(Sort.Direction.ASC),
	STATUS(Sort.Direction.ASC),
	PAYMENT(Sort.Direction.ASC),
	ITEMS(Sort.Direction.DESC),
	TOTAL(Sort.Direction.DESC);

	private final Sort.Direction firstDirection;
}
