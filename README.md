# Lost and Found Community

## Objective

The objective of the Lost and Found Community application is to provide a convenient platform where people can share information about lost and found items. This application helps community members find their missing belongings by posting item photos and descriptions and exploring posts shared by others.

## Introduction

Lost and Found Community is an Android application developed to connect people who have lost or found items. Users can create accounts, log in, share photos and descriptions of lost or found items, and explore posts in a common community feed.

The application provides a simple and user-friendly interface where users can manage their own posts and search for items shared by other community members. It uses Firebase Authentication for user authentication, Firebase Realtime Database for storing post information, and Cloudinary for image storage.

## Features

### For Community Members:

#### Account Management

- Create a new account using email and password.
- Log in securely to access the application.
- Reset password when needed.
- Log out from the application.

#### Item Post Management

- Create posts by uploading item photos and writing captions.
- Edit previously created posts.
- Delete personal posts.
- View all posts created by the logged-in user.

#### Community Feed

- Explore posts shared by other community members.
- View photos and descriptions of lost and found items.
- Search for posts to find specific items.

#### Navigation

- Access different application sections through the navigation drawer.
- Easily navigate between the community feed and personal posts.
- Use the logout option from the navigation drawer.

## Workflow

### Community Members:

1. Open the application.
2. Create an account or log in using existing credentials.
3. Explore the community feed.
4. Search for lost or found items.
5. Create a post by uploading an image and adding a caption.
6. View and manage personal posts.
7. Edit or delete previously created posts.
8. Log out when finished.

## Methodology

The Lost and Found Community application is developed using Kotlin as the programming language and XML for designing the user interface in Android Studio. Firebase Authentication is used for user registration, login, and password reset. Firebase Realtime Database stores post information, while Cloudinary is used to upload and store images. Glide is used to load images efficiently in the application.

The application follows an activity-based Android structure and provides separate screens for authentication, the community feed, post creation, post editing, and personal post management.

## Application Benefits

- Helps people find their lost belongings through community participation.
- Allows users to share information about lost and found items easily.
- Provides a common platform for viewing item-related posts.
- Makes it easier to manage personal posts.
- Offers a simple and user-friendly interface.
- Encourages cooperation and communication within a community.


## Screenshots

### Account Management

<table align="center">
  <tr>
    <td align="center" style="padding: 10px;">
      <img src="screenshots/01_login.jpg" alt="Login" width="260">
    </td>
    <td align="center" style="padding: 10px;">
      <img src="screenshots/02_create_account.jpg" alt="Create Account" width="260">
    </td>
    <td align="center" style="padding: 10px;">
      <img src="screenshots/05_reset_password.jpg" alt="Reset Password" width="260">
    </td>
  </tr>
</table>

### Community Feed

<table align="center">
  <tr>
    <td align="center" style="padding: 10px;">
      <img src="screenshots/03_feed.jpg" alt="Community Feed" width="260">
    </td>
  </tr>
</table>

### Navigation Drawer and Logout

<table align="center">
  <tr>
    <td align="center" style="padding: 10px;">
      <img src="screenshots/04_%20navigation_%20drawer_%20and_logout%20.jpg" alt="Navigation Drawer and Logout" width="260">
    </td>
  </tr>
</table>

### Post Management

<table align="center">
  <tr>
    <td align="center" style="padding: 10px;">
      <img src="screenshots/06_create_post.jpg" alt="Create Post" width="260">
    </td>
    <td align="center" style="padding: 10px;">
      <img src="screenshots/07_your_posts.jpg" alt="Your Posts" width="260">
    </td>
  </tr>
</table>


## Getting Started

1. Clone the repository.
2. Open the project in Android Studio.
3. Wait for Gradle synchronization to complete.
4. Configure Firebase and Cloudinary.
5. Build and run the application on an Android emulator or physical device.

### Clone Repository

```bash
git clone https://github.com/farzanaaktherfam/LostandFoundCommunity.git
```

## Requirements

- Android Studio
- Android SDK
- Kotlin
- JDK
- Internet Connection
- Firebase Account
- Cloudinary Account

## Contributions

Contributions to the project are welcome. If you encounter any issues or have suggestions for improvements, feel free to submit issues or pull requests through the GitHub repository.

## Contact

For questions, suggestions, or feedback regarding the Lost and Found Community application, please visit the GitHub repository:

https://github.com/farzanaaktherfam/LostandFoundCommunity

## Author

**Farzana Akter** (2320372)  
**CSE 0613-4145 - Mobile Apps Development**  
*Department of Computer Science and Engineering*  
*University of Brahmanbaria*  
**Year:** 2026
