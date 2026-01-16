import { UserContext } from './UserContext';
import type { IUserService } from '../services/UserService';

interface UserProviderProps {
  userService: IUserService;
  children: React.ReactNode;
}

export function UserProvider({ userService, children }: UserProviderProps) {
  return (
    <UserContext.Provider value={{ userService }}>
      {children}
    </UserContext.Provider>
  );
}
