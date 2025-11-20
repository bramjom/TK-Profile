package apap.ti._5.flight_2306213136_be.security.service;

import java.util.HashSet;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import apap.ti._5.flight_2306213136_be.model.auth.Customer;
import apap.ti._5.flight_2306213136_be.model.auth.Staff;
import apap.ti._5.flight_2306213136_be.repository.CustomerRepository;
import apap.ti._5.flight_2306213136_be.repository.StaffRepository;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    @Autowired
    private StaffRepository staffRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // Try to find as Staff first
        var staffOpt = staffRepository.findByUsernameAndIsDeletedFalse(username);
        if (staffOpt.isPresent()) {
            Staff staff = staffOpt.get();
            Set<GrantedAuthority> grantedAuthoritySet = new HashSet<>();
            grantedAuthoritySet.add(new SimpleGrantedAuthority(staff.getRole().name()));
            
            return new User(staff.getUsername(), staff.getPassword(), grantedAuthoritySet);
        }

        // Try to find as Customer
        var customerOpt = customerRepository.findByUsernameAndIsDeletedFalse(username);
        if (customerOpt.isPresent()) {
            Customer customer = customerOpt.get();
            Set<GrantedAuthority> grantedAuthoritySet = new HashSet<>();
            grantedAuthoritySet.add(new SimpleGrantedAuthority("CUSTOMER"));
            
            return new User(customer.getUsername(), customer.getPassword(), grantedAuthoritySet);
        }

        throw new UsernameNotFoundException("User not found with username: " + username);
    }
}
