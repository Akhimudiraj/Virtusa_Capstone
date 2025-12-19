import { Pipe, PipeTransform } from '@angular/core';

@Pipe({
	name: 'currencyFormat',
	standalone: true
})
export class CurrencyFormatPipe implements PipeTransform {
	transform(value: number | string | null | undefined, currency: string = 'USD'): string {
		if (value === null || value === undefined || value === '') return '';
		const num = typeof value === 'number' ? value : parseFloat(String(value));
		if (isNaN(num)) return String(value);

		if (num >= 1000000) {
			return `${currency} ${(num / 1000000).toFixed(1)}M`;
		} else if (num >= 1000) {
			return `${currency} ${(num / 1000).toFixed(1)}K`;
		}
		return `${currency} ${num}`;
	}
}
