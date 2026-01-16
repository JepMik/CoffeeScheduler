import { useState, useEffect } from 'react';
import type { User } from './types/users';
import styles from './UserList.module.css';
import { useUserService } from './context/UseUserService';
import { UserCard } from './UserCard';

function UserList() {
  const [users, setUsers] = useState<User[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const userService = useUserService();

  useEffect(() => {
    const loadUsers = async () => {
      try {
        setLoading(true);
        setError(null);
        const data = await userService.getUsers();
        setUsers(data);
      } catch (err) {
        setError('Failed to load users');
        console.error(err);
      } finally {
        setLoading(false);
      }
    };

    loadUsers();
  }, [userService]);
  
  if (loading) {
    return <div className={styles['user-list']}>Loading users...</div>;
  }

  if (error) {
    return <div className={`${styles['user-list']} ${styles.error}`}>{error}</div>;
  }

  return (
    <div className={styles['user-list']}>
      {users.length === 0 ? (
        <p>No users found.</p>
      ) : (
        <ul>
          {users.map((user) => (
            <UserCard key={user.id} user={user} />
          ))}
        </ul>
      )}
    </div>
  );
}

export default UserList;
