import { describe, it, expect, vi } from 'vitest';
import { render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import BarcodeScannerWidget from '../components/BarcodeScannerWidget';

describe('BarcodeScannerWidget', () => {
  it('calls onScan when a barcode is entered manually or via USB scanner', async () => {
    const user = userEvent.setup();
    const onScan = vi.fn();
    render(<BarcodeScannerWidget onScan={onScan} />);

    const input = screen.getByLabelText('Barcode input');
    await user.type(input, '8901234567890{Enter}');

    expect(onScan).toHaveBeenCalledTimes(1);
    expect(onScan).toHaveBeenCalledWith('8901234567890');
  });
});
