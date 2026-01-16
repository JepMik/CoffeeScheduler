import { createContext } from 'react';
import type { IUserService } from '../services/UserService';

export interface UserContextType {
  userService: IUserService;
}

// Create the UserContext with an undefined default value if no provider is used
export const UserContext = createContext<UserContextType | undefined>(undefined);
