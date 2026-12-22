import { describe, it, expect } from 'vitest';
import { render, screen } from '@testing-library/react';
import { BrowserRouter } from 'react-router-dom';
import { AuthProvider } from '../context/AuthContext';
import LoginPage from '../pages/LoginPage';
import { StatusBadge } from '../components/Common';

describe('STOCKPILOT Frontend Core', () => {
  it('renders Sign In page with username, password, and submit button', () => {
    render(
      <AuthProvider>
        <BrowserRouter>
          <LoginPage />
        </BrowserRouter>
      </AuthProvider>
    );
    expect(screen.getByText('Sign in to STOCKPILOT')).toBeInTheDocument();
    expect(screen.getByLabelText(/username/i)).toBeInTheDocument();
    expect(screen.getByLabelText(/^password$/i)).toBeInTheDocument();
    expect(screen.getByRole('button', { name: /sign in to workspace/i })).toBeInTheDocument();
  });

  it('renders StatusBadge labels accurately', () => {
    render(<StatusBadge status="SERIALIZED" />);
    expect(screen.getByText('SERIALIZED')).toBeInTheDocument();
  });
});
