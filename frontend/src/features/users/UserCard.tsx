import type { User } from "./types/users";
import styles from './UserList.module.css';

interface UserCardProps {
    user: User;
}

export function UserCard({ user }: UserCardProps) {
    return (
    <li className={styles['user-item']}>
      <img src={user.img} alt={user.name} className={styles['user-avatar']} />
      <div className={styles['user-info']}>
        <h3>{user.name}</h3>
        <div className={styles['drink-tags']}>
          {user.likes.map(drink => (
            <span key={drink} className={`${styles['drink-tag']} ${styles[drink.toLowerCase()]}`}>
              {drink}
            </span>
          ))}
        </div>
      </div>
    </li>
  )
}