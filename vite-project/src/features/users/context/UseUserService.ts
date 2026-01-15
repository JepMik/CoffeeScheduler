import { useContext } from 'react';
import { UserContext } from './UserContext';

export function useUserService() {
  const context = useContext(UserContext);
  if (!context) {
    throw new Error('useUserService must be used within UserProvider');
  }
  return context.userService;
}
