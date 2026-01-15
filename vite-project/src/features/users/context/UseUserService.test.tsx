// src/features/users/context/useUserService.test.tsx
import { describe, it, expect } from 'vitest';
import { renderHook } from '@testing-library/react';
import { useUserService } from './UseUserService';
import { UserProvider } from './UserProvider';
import { MockUserService } from '../services/__mocks__/MockUserService';

describe('useUserService', () => {
  it('returns the injected service', () => {
    const mockService = new MockUserService();
    
    const wrapper = ({ children }: { children: React.ReactNode }) => (
      <UserProvider userService={mockService}>{children}</UserProvider>
    );
    
    const { result } = renderHook(() => useUserService(), { wrapper });
    
    expect(result.current).toBe(mockService);
  });

  it('throws error when used outside provider', () => {
    expect(() => {
      renderHook(() => useUserService());
    }).toThrow('useUserService must be used within UserProvider');
  });
});